package uk.gov.justice.digital.hmpps.departmentsapi.departments

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import uk.gov.justice.hmpps.kotlin.common.ErrorResponse

@RestController
@RequestMapping("/staff-mappings", produces = [MediaType.APPLICATION_JSON_VALUE])
class StaffDepartmentResource(private val service: DepartmentService) {

  @Tag(name = "Staff departments")
  @Operation(
    summary = "Assign a staff member to a department at an establishment",
    description = "Creates the assignment of the staff member to the department at the establishment, or does nothing if it already exists. The department must be active at the establishment. Requires the `ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RW` role.",
    security = [SecurityRequirement(name = "bearerAuth")],
    responses = [
      ApiResponse(
        responseCode = "204",
        description = "Staff member is assigned to the department at the establishment",
      ),
      ApiResponse(
        responseCode = "400",
        description = "The request body is missing or invalid, or the department is not active at the establishment",
        content = [Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = Schema(implementation = ErrorResponse::class))],
      ),
      ApiResponse(
        responseCode = "401",
        description = "Unauthorized to access this endpoint",
        content = [Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = Schema(implementation = ErrorResponse::class))],
      ),
      ApiResponse(
        responseCode = "403",
        description = "Forbidden to access this endpoint. The token does not have the `ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RW` role.",
        content = [Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = Schema(implementation = ErrorResponse::class))],
      ),
      ApiResponse(
        responseCode = "404",
        description = "No department exists with the given slug",
        content = [Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = Schema(implementation = ErrorResponse::class))],
      ),
    ],
  )
  @PutMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @PreAuthorize("hasAuthority('ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RW')")
  fun assignStaffToDepartment(@RequestBody request: StaffDepartmentRequest) = service.assignStaffToDepartment(
    staffId = request.staffId,
    departmentSlug = request.departmentSlug,
    establishmentId = request.establishmentCode,
  )
}
