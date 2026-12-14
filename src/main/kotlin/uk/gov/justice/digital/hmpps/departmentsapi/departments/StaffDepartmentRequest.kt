package uk.gov.justice.digital.hmpps.departmentsapi.departments

data class StaffDepartmentRequest(
  val staffId: Long,
  val departmentSlug: String,
  val establishmentCode: String,
)
