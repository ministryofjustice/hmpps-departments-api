package uk.gov.justice.digital.hmpps.departmentsapi.departments

import jakarta.validation.ValidationException
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class DepartmentService(
  private val repository: DepartmentRepository,
  private val establishmentDepartmentRepository: EstablishmentDepartmentRepository,
  private val staffDepartmentRepository: StaffDepartmentRepository,
) {

  fun getActiveDepartments(establishmentId: String): List<DepartmentResponse> = repository
    .findActiveByEstablishmentId(establishmentId)
    .map { it.toDto() }

  fun getActiveDepartmentsForStaff(staffId: Long, establishmentId: String): List<DepartmentResponse> = repository
    .findActiveByStaffIdAndEstablishmentId(staffId, establishmentId)
    .map { it.toDto() }

  @Transactional
  fun assignStaffToDepartment(staffId: Long, departmentSlug: String, establishmentId: String) {
    val department = repository.findBySlug(departmentSlug)
      ?: throw DepartmentNotFoundException(departmentSlug)

    if (!establishmentDepartmentRepository.existsByDepartmentIdAndEstablishmentIdAndActiveTrue(department.id, establishmentId)) {
      throw ValidationException("Department '$departmentSlug' is not active at establishment '$establishmentId'")
    }

    if (!staffDepartmentRepository.existsByStaffIdAndDepartmentIdAndEstablishmentId(staffId, department.id, establishmentId)) {
      staffDepartmentRepository.save(StaffDepartmentModel(UUID.randomUUID(), department.id, establishmentId, staffId))
      log.info("Added staff member {} to department '{}' at establishment {}", staffId, departmentSlug, establishmentId)
    }
  }

  private companion object {
    private val log = LoggerFactory.getLogger(DepartmentService::class.java)
  }
}

private fun DepartmentModel.toDto() = DepartmentResponse(
  name = name,
  slug = slug,
)
