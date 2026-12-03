package uk.gov.justice.digital.hmpps.departmentsapi.departments

import org.springframework.stereotype.Service

@Service
class DepartmentService(private val repository: DepartmentRepository) {

  fun getActiveDepartments(establishmentId: String): List<DepartmentResponse> = repository
    .findActiveByEstablishmentId(establishmentId)
    .map { it.toDto() }

  fun getActiveDepartmentsForStaff(staffId: Long, establishmentId: String): List<DepartmentResponse> = repository
    .findActiveByStaffIdAndEstablishmentId(staffId, establishmentId)
    .map { it.toDto() }
}

private fun DepartmentModel.toDto() = DepartmentResponse(
  name = name,
  slug = slug,
)
