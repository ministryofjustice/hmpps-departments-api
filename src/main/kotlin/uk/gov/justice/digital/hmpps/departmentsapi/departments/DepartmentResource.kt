package uk.gov.justice.digital.hmpps.departmentsapi.departments

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import uk.gov.justice.hmpps.kotlin.common.ErrorResponse

@RestController
@RequestMapping("/departments", produces = [MediaType.APPLICATION_JSON_VALUE])
class DepartmentResource(private val service: DepartmentService) {

  @Tag(name = "Establishment departments")
  @Operation(
    summary = "Get active departments for an establishment",
    description = "Returns the active departments for the given establishment. Requires either the `ROLE_DEPARTMENTS__DEPARTMENTS_RW` or `ROLE_DEPARTMENTS__DEPARTMENTS_RO` role.",
    security = [SecurityRequirement(name = "bearerAuth")],
    responses = [
      ApiResponse(
        responseCode = "200",
        description = "Active departments returned successfully",
        content = [
          Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            array = ArraySchema(schema = Schema(implementation = DepartmentResponse::class)),
          ),
        ],
      ),
      ApiResponse(
        responseCode = "401",
        description = "Unauthorized to access this endpoint",
        content = [Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = Schema(implementation = ErrorResponse::class))],
      ),
      ApiResponse(
        responseCode = "403",
        description = "Forbidden to access this endpoint. The token does not have either the `ROLE_DEPARTMENTS__DEPARTMENTS_RW` or `ROLE_DEPARTMENTS__DEPARTMENTS_RO` role.",
        content = [Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = Schema(implementation = ErrorResponse::class))],
      ),
    ],
  )
  @GetMapping("/activeAt/{establishmentCode}")
  @PreAuthorize("hasAnyAuthority('ROLE_DEPARTMENTS__DEPARTMENTS_RW', 'ROLE_DEPARTMENTS__DEPARTMENTS_RO')")
  fun getActiveDepartments(
    @PathVariable("establishmentCode") establishmentCode: String,
  ): List<DepartmentResponse> = service.getActiveDepartments(establishmentCode)

  @Tag(name = "Staff departments")
  @Operation(
    summary = "Get active departments for a staff member at an establishment",
    description = "Returns the departments the given staff member is assigned to that are also active at the given establishment. Requires either the `ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RW` or `ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RO` role.",
    security = [SecurityRequirement(name = "bearerAuth")],
    responses = [
      ApiResponse(
        responseCode = "200",
        description = "Active departments for the staff member returned successfully",
        content = [
          Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            array = ArraySchema(schema = Schema(implementation = DepartmentResponse::class)),
          ),
        ],
      ),
      ApiResponse(
        responseCode = "401",
        description = "Unauthorized to access this endpoint",
        content = [Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = Schema(implementation = ErrorResponse::class))],
      ),
      ApiResponse(
        responseCode = "403",
        description = "Forbidden to access this endpoint. The token does not have either the `ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RW` or `ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RO` role.",
        content = [Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = Schema(implementation = ErrorResponse::class))],
      ),
    ],
  )
  @GetMapping("/activeAt/{establishmentCode}/forStaff/{staffId}")
  @PreAuthorize("hasAnyAuthority('ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RW', 'ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RO')")
  fun getActiveDepartmentsForStaff(
    @PathVariable("establishmentCode") establishmentCode: String,
    @PathVariable("staffId") staffId: Long,
  ): List<DepartmentResponse> = service.getActiveDepartmentsForStaff(staffId, establishmentCode)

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
        description = "The department is not active at the establishment",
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
  @PutMapping("/{departmentSlug}/activeAt/{establishmentCode}/forStaff/{staffId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @PreAuthorize("hasAuthority('ROLE_DEPARTMENTS__STAFF_ASSIGNMENTS_RW')")
  fun assignStaffToDepartment(
    @PathVariable("departmentSlug") departmentSlug: String,
    @PathVariable("establishmentCode") establishmentCode: String,
    @PathVariable("staffId") staffId: Long,
  ) = service.assignStaffToDepartment(staffId, departmentSlug, establishmentCode)
}
