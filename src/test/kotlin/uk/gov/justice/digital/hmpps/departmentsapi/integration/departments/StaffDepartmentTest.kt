package uk.gov.justice.digital.hmpps.departmentsapi.integration.departments

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import uk.gov.justice.digital.hmpps.departmentsapi.departments.DepartmentModel
import uk.gov.justice.digital.hmpps.departmentsapi.departments.DepartmentRepository
import uk.gov.justice.digital.hmpps.departmentsapi.departments.EstablishmentDepartmentModel
import uk.gov.justice.digital.hmpps.departmentsapi.departments.EstablishmentDepartmentRepository
import uk.gov.justice.digital.hmpps.departmentsapi.departments.StaffDepartmentModel
import uk.gov.justice.digital.hmpps.departmentsapi.departments.StaffDepartmentRepository
import uk.gov.justice.digital.hmpps.departmentsapi.integration.IntegrationTestBase
import java.util.UUID

class StaffDepartmentTest : IntegrationTestBase() {

  @Autowired
  private lateinit var departmentRepository: DepartmentRepository

  @Autowired
  private lateinit var establishmentDepartmentRepository: EstablishmentDepartmentRepository

  @Autowired
  private lateinit var staffDepartmentRepository: StaffDepartmentRepository

  @BeforeEach
  fun setUp() {
    staffDepartmentRepository.deleteAll()
    establishmentDepartmentRepository.deleteAll()
    departmentRepository.deleteAll()
  }

  @Test
  fun `returns only departments the staff member is assigned to that are active at the establishment`() {
    val assignedAndActive = departmentRepository.save(DepartmentModel(UUID.randomUUID(), "Safer Custody", "safer-custody"))
    val assignedButInactive = departmentRepository.save(DepartmentModel(UUID.randomUUID(), "Reception", "reception"))
    val assignedToOtherStaff = departmentRepository.save(DepartmentModel(UUID.randomUUID(), "Healthcare", "healthcare"))
    val assignedAtOtherEstablishment = departmentRepository.save(DepartmentModel(UUID.randomUUID(), "Chaplaincy", "chaplaincy"))
    establishmentDepartmentRepository.save(EstablishmentDepartmentModel(UUID.randomUUID(), assignedAndActive.id, "MDI", true))
    establishmentDepartmentRepository.save(EstablishmentDepartmentModel(UUID.randomUUID(), assignedButInactive.id, "MDI", false))
    establishmentDepartmentRepository.save(EstablishmentDepartmentModel(UUID.randomUUID(), assignedToOtherStaff.id, "MDI", true))
    establishmentDepartmentRepository.save(EstablishmentDepartmentModel(UUID.randomUUID(), assignedAtOtherEstablishment.id, "LEI", true))
    staffDepartmentRepository.save(StaffDepartmentModel(UUID.randomUUID(), assignedAndActive.id, "MDI", 485926L))
    staffDepartmentRepository.save(StaffDepartmentModel(UUID.randomUUID(), assignedButInactive.id, "MDI", 485926L))
    staffDepartmentRepository.save(StaffDepartmentModel(UUID.randomUUID(), assignedToOtherStaff.id, "MDI", 111111L))
    staffDepartmentRepository.save(StaffDepartmentModel(UUID.randomUUID(), assignedAtOtherEstablishment.id, "LEI", 485926L))

    webTestClient.get().uri("/departments/activeAt/MDI/forStaff/485926")
      .headers(setAuthorisation(scopes = listOf(), roles = listOf("ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RO")))
      .exchange()
      .expectStatus().isOk
      .expectBody()
      .jsonPath("$.length()").isEqualTo(1)
      .jsonPath("$[0].name").isEqualTo("Safer Custody")
      .jsonPath("$[0].slug").isEqualTo("safer-custody")
  }

  @Test
  fun `returns an empty list when the staff member has no active departments at the establishment`() {
    val department = departmentRepository.save(DepartmentModel(UUID.randomUUID(), "Reception", "reception"))
    establishmentDepartmentRepository.save(EstablishmentDepartmentModel(UUID.randomUUID(), department.id, "MDI", true))
    staffDepartmentRepository.save(StaffDepartmentModel(UUID.randomUUID(), department.id, "MDI", 111111L))

    webTestClient.get().uri("/departments/activeAt/MDI/forStaff/485926")
      .headers(setAuthorisation(scopes = listOf(), roles = listOf("ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RW")))
      .exchange()
      .expectStatus().isOk
      .expectBody()
      .jsonPath("$.length()").isEqualTo(0)
  }

  @Test
  fun `returns forbidden without a staff assignments role, even with the read scope`() {
    webTestClient.get().uri("/departments/activeAt/MDI/forStaff/485926")
      .headers(setAuthorisation(roles = listOf("ROLE_DEPARTMENTS__DEPARTMENTS_RW")))
      .exchange()
      .expectStatus().isForbidden
  }
}
