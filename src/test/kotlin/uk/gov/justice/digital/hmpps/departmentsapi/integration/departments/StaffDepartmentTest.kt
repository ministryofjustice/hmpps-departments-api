package uk.gov.justice.digital.hmpps.departmentsapi.integration.departments

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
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

  @Test
  fun `assigns a staff member to an active department at an establishment`() {
    val department = departmentRepository.save(DepartmentModel(UUID.randomUUID(), "Reception", "reception"))
    establishmentDepartmentRepository.save(EstablishmentDepartmentModel(UUID.randomUUID(), department.id, "MDI", true))

    webTestClient.put().uri("/staff-mappings").bodyValue(mapOf("staffId" to 485926L, "departmentSlug" to "reception", "establishmentCode" to "MDI"))
      .headers(setAuthorisation(roles = listOf("ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RW")))
      .exchange()
      .expectStatus().isNoContent

    val assignments = staffDepartmentRepository.findAll()
    assertThat(assignments).hasSize(1)
    assertThat(assignments.first().staffId).isEqualTo(485926L)
    assertThat(assignments.first().departmentId).isEqualTo(department.id)
    assertThat(assignments.first().establishmentId).isEqualTo("MDI")
  }

  @Test
  fun `assigning an existing assignment again does not create a duplicate`() {
    val department = departmentRepository.save(DepartmentModel(UUID.randomUUID(), "Reception", "reception"))
    establishmentDepartmentRepository.save(EstablishmentDepartmentModel(UUID.randomUUID(), department.id, "MDI", true))
    staffDepartmentRepository.save(StaffDepartmentModel(UUID.randomUUID(), department.id, "MDI", 485926L))

    webTestClient.put().uri("/staff-mappings").bodyValue(mapOf("staffId" to 485926L, "departmentSlug" to "reception", "establishmentCode" to "MDI"))
      .headers(setAuthorisation(roles = listOf("ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RW")))
      .exchange()
      .expectStatus().isNoContent

    assertThat(staffDepartmentRepository.findAll()).hasSize(1)
  }

  @Test
  fun `returns not found when the department slug does not exist`() {
    webTestClient.put().uri("/staff-mappings").bodyValue(mapOf("staffId" to 485926L, "departmentSlug" to "unknown-department", "establishmentCode" to "MDI"))
      .headers(setAuthorisation(roles = listOf("ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RW")))
      .exchange()
      .expectStatus().isNotFound

    assertThat(staffDepartmentRepository.findAll()).isEmpty()
  }

  @Test
  fun `returns bad request when the department is not active at the establishment`() {
    val department = departmentRepository.save(DepartmentModel(UUID.randomUUID(), "Reception", "reception"))
    establishmentDepartmentRepository.save(EstablishmentDepartmentModel(UUID.randomUUID(), department.id, "MDI", false))

    webTestClient.put().uri("/staff-mappings").bodyValue(mapOf("staffId" to 485926L, "departmentSlug" to "reception", "establishmentCode" to "MDI"))
      .headers(setAuthorisation(roles = listOf("ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RW")))
      .exchange()
      .expectStatus().isBadRequest

    assertThat(staffDepartmentRepository.findAll()).isEmpty()
  }

  @Test
  fun `assigning a staff member is forbidden with only the staff assignments read role`() {
    webTestClient.put().uri("/staff-mappings").bodyValue(mapOf("staffId" to 485926L, "departmentSlug" to "reception", "establishmentCode" to "MDI"))
      .headers(setAuthorisation(roles = listOf("ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RO")))
      .exchange()
      .expectStatus().isForbidden
  }

  @Test
  fun `returns bad request when the request body is not valid json`() {
    webTestClient.put().uri("/staff-mappings").contentType(MediaType.APPLICATION_JSON).bodyValue("{\"staffId\":")
      .headers(setAuthorisation(roles = listOf("ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RW")))
      .exchange()
      .expectStatus().isBadRequest
  }
}
