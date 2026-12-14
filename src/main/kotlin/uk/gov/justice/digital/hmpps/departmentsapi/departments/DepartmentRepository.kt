package uk.gov.justice.digital.hmpps.departmentsapi.departments

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface DepartmentRepository : JpaRepository<DepartmentModel, UUID> {

  fun findBySlug(slug: String): DepartmentModel?

  @Query(
    """
    select d from DepartmentModel d
    where exists (
      select 1 from EstablishmentDepartmentModel ed
      where ed.departmentId = d.id
        and ed.establishmentId = :establishmentId
        and ed.active = true
    )
    """,
  )
  fun findActiveByEstablishmentId(@Param("establishmentId") establishmentId: String): List<DepartmentModel>

  @Query(
    """
    select d from StaffDepartmentModel sd
    join DepartmentModel d on d.id = sd.departmentId
    join EstablishmentDepartmentModel ed
      on ed.departmentId = d.id
      and ed.establishmentId = sd.establishmentId
    where sd.staffId = :staffId
      and sd.establishmentId = :establishmentId
      and ed.active = true
    """,
  )
  fun findActiveByStaffIdAndEstablishmentId(
    @Param("staffId") staffId: Long,
    @Param("establishmentId") establishmentId: String,
  ): List<DepartmentModel>
}
