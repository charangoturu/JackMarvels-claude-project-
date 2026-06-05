package com.jackmarvels.backend.service;

import com.jackmarvels.backend.dto.request.CreateSchoolRequest;
import com.jackmarvels.backend.dto.response.PagedResponseDTO;
import com.jackmarvels.backend.dto.response.SchoolResponseDTO;
import com.jackmarvels.backend.dto.response.UserResponseDTO;
import com.jackmarvels.backend.entity.Role;
import com.jackmarvels.backend.entity.SchoolMaster;
import com.jackmarvels.backend.entity.UserMaster;
import com.jackmarvels.backend.exception.BusinessException;
import com.jackmarvels.backend.exception.DuplicateResourceException;
import com.jackmarvels.backend.exception.ResourceNotFoundException;
import com.jackmarvels.backend.repository.RoleRepository;
import com.jackmarvels.backend.repository.SchoolMasterRepository;
import com.jackmarvels.backend.repository.SchoolSpecification;
import com.jackmarvels.backend.repository.UserMasterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor            // ← constructor injection, no @Autowired
public class SchoolService {

    private final SchoolMasterRepository schoolRepository;
    private final UserMasterRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    // ─────────────────────────────────────────────────────────
    //  CREATE SCHOOL + AUTO PROVISION PORTAL USER
    // ─────────────────────────────────────────────────────────

    @Transactional                  // ← ONE atomic unit
    public SchoolCreationResult createSchool(CreateSchoolRequest request, UserMaster createdByUser){

        log.info("Creating school:{} by user:{}", request.getName(), createdByUser.getUsername());

        // ── 1. Duplicate checks ───────────────────────────────
        if(schoolRepository.existsByEmail(request.getEmail())){
            throw new DuplicateResourceException("School with email already exists: " + request.getEmail());
        }
        if(schoolRepository.existsBySchoolCode(request.getBranchCode())){
            throw new DuplicateResourceException("School with branch code already exists:" + request.getBranchCode());
        }

        // ── 2. Build and save school ──────────────────────────
        SchoolMaster school = SchoolMaster.builder()
                .schoolName(request.getName())
                .email(request.getEmail())
                .schoolCode(request.getBranchCode())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .contactName(request.getContactName())
                .contactPhone(request.getContactPhone())
                .status(resolveStatus(request.getStatus()))
                .createdBy(createdByUser)
                .createdByRole(createdByUser.getRole().getRoleName())
                .build();

        // ── 3. saveAndFlush() — critical step ─────────────────
        // save() stages the entity but may not hit DB immediately.
        // saveAndFlush() forces DB write NOW so school.getId() is populated.
        // We need school.getId() for the FK in UserMaster.school below.
        SchoolMaster savedSchool = schoolRepository.saveAndFlush(school);

        log.info("School saved with id: {}",savedSchool.getId());

        // ── 4. Find the SCHOOL portal role ────────────────────
        Role schoolRole = roleRepository.findByRoleName("SCHOOL")
                .orElseThrow(()->new BusinessException(
                        "SCHOOL role not found in database. Contact administrator."));

        // ── 5. Generate temporary password ────────────────────
        String tempPassword = generateTempPassword();
        String hashedPassword = passwordEncoder.encode(tempPassword);

        // ── 6. Build and save portal user ─────────────────────
        UserMaster PortalUser = UserMaster.builder()
                .username(request.getEmail())          // email as username
                .email(request.getEmail())
                .passwordHash(hashedPassword)
                .fullName(request.getContactName())
                .role(schoolRole)
                .school(savedSchool)                   // FK to school — needs savedSchool.getId()
                .active(true)
                .passwordChangeRequired(true)          // force change on first login
                .build();

        UserMaster savedUser = userRepository.save(PortalUser);

        log.info("Portal user created for school: {}", savedSchool.getSchoolCode());

        // ── 7. Return both objects ────────────────────────────
        return new SchoolCreationResult(
                mapToSchoolResponse(savedSchool),
                mapToUserResponse(savedUser),
                tempPassword                               // sent via email later
        );
    }

    // ─────────────────────────────────────────────────────────
    //  LIST SCHOOLS WITH DYNAMIC FILTER + PAGINATION
    // ─────────────────────────────────────────────────────────

    @Transactional(readOnly = true)         // ← read-only = DB optimization
    public PagedResponseDTO<SchoolResponseDTO> listSchools(String name,String city, String status, int page, int size){

        // Cap page size to prevent abuse
        int cappedSize = Math.min(size, 100);

        // Spring Data pages are 0-based; UI sends 1-based
        Pageable pageable = PageRequest.of(Math.max(0,page-1),cappedSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        // Build dynamic specifications
        Specification<SchoolMaster> spec = Specification
                .where(SchoolSpecification.hasName(name))
                .and(SchoolSpecification.hasCity(city))
                .and(SchoolSpecification.hasStatus(resolveStatusNullable(status)));

        Page<SchoolMaster> schoolPage = schoolRepository.findAll(spec,pageable);

        List<SchoolResponseDTO> content = schoolPage.getContent()
                .stream()
                .map(this::mapToSchoolResponse)
                .toList();

        return PagedResponseDTO.<SchoolResponseDTO>builder()
                .content(content)
                .page(page)
                .size(cappedSize)
                .totalElements(schoolPage.getTotalElements())
                .totalPages(schoolPage.getTotalPages())
                .last(schoolPage.isLast())
                .build();
    }

    // ─────────────────────────────────────────────────────────
    //  GET SINGLE SCHOOL
    // ─────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public SchoolResponseDTO getSchoolById(Long id){
        SchoolMaster school = schoolRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("School not found with id: " + id));
        return mapToSchoolResponse(school);
    }

    // ─────────────────────────────────────────────────────────
    //  UPDATE SCHOOL STATUS
    // ─────────────────────────────────────────────────────────

    @Transactional
    public SchoolResponseDTO updateSchoolStatus(Long id,String status, UserMaster updatedByUser){
            SchoolMaster school = schoolRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "School not found with id: " + id));

            SchoolMaster.SchoolStatus newStatus = resolveStatus(status);
            school.setStatus(newStatus);

            // No explicit save() needed here!
            // @Transactional tracks changes to managed entities automatically.
            // When the method exits, Hibernate flushes the change to DB.
            log.info("School {} status updated to {} by {}",
                    id, newStatus, updatedByUser.getUsername());

            return mapToSchoolResponse(school);
    }

    // ─────────────────────────────────────────────────────────
    //  PRIVATE HELPERS
    // ─────────────────────────────────────────────────────────

    private String generateTempPassword() {
        // UUID-based — collision resistant, random enough for temp password
        return "Temp@" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    private SchoolMaster.SchoolStatus resolveStatus(String status){
        if(status == null || status.isBlank()){
            return SchoolMaster.SchoolStatus.ACTIVE;        // default
        }
        try{
            return SchoolMaster.SchoolStatus.valueOf(status.toUpperCase());
        }catch (IllegalArgumentException e){
            throw new BusinessException("Invalid status value: " + status);
        }
    }

    private SchoolMaster.SchoolStatus resolveStatusNullable(String status) {
        if (status == null || status.isBlank()) return null;
        try {
            return SchoolMaster.SchoolStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;                               // ignore invalid filter value
        }
    }

    // ─── Entity → DTO mappers ──────────────────────────────

    private SchoolResponseDTO mapToSchoolResponse(SchoolMaster school) {
        return SchoolResponseDTO.builder()
                .id(school.getId())
                .schoolCode(school.getSchoolCode())
                .schoolName(school.getSchoolName())
                .email(school.getEmail())
                .address(school.getAddress())
                .city(school.getCity())
                .state(school.getState())
                .pincode(school.getPincode())
                .contactName(school.getContactName())
                .contactPhone(school.getContactPhone())
                .status(school.getStatus().name())
                .createdByRole(school.getCreatedByRole())
                .createdAt(school.getCreatedAt())
                .build();
    }

    private UserResponseDTO mapToUserResponse(UserMaster user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().getRoleName())
                .active(user.isActive())
                .passwordChangeRequired(user.isPasswordChangeRequired())
                .createdAt(user.getCreatedAt())
                .build();
    }

    // ─────────────────────────────────────────────────────────
    //  INNER RESULT CLASS
    // ─────────────────────────────────────────────────────────

    public record SchoolCreationResult(
            SchoolResponseDTO school,
            UserResponseDTO user,
            String temporaryPassword
    ) {}
}