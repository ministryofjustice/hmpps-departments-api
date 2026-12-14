package uk.gov.justice.digital.hmpps.departmentsapi.departments

class DepartmentNotFoundException(slug: String) : RuntimeException("Department with slug '$slug' not found")
