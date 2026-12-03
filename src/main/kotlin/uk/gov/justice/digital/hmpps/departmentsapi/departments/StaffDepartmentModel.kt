package uk.gov.justice.digital.hmpps.departmentsapi.departments

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "staff_departments")
data class StaffDepartmentModel(
  @Id
  @Column(name = "id")
  val id: UUID,

  @Column(name = "department_id", nullable = false)
  val departmentId: UUID,

  @Column(name = "establishment_id", nullable = false)
  val establishmentId: String,

  @Column(name = "staff_id", nullable = false)
  val staffId: Long,
)
