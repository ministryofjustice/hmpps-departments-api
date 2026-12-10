package uk.gov.justice.digital.hmpps.departmentsapi.departments

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface StaffDepartmentRepository : JpaRepository<StaffDepartmentModel, UUID> {
  fun existsByStaffIdAndDepartmentIdAndEstablishmentId(staffId: Long, departmentId: UUID, establishmentId: String): Boolean
}
