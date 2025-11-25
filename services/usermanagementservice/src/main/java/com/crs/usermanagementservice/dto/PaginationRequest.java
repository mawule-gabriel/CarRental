package com.crs.usermanagementservice.dto;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
/**
 * A DTO representing pagination and sorting parameters for pageable queries.
 * <p>
 * Provides default values for missing or null inputs and supports conversion
 * to a {@link Pageable} object used in Spring Data repositories.
 * The sortBy field can be customized per entity using the overloaded toPageable() method.
 *
 * @param page    the zero-based page index (defaults to 0 if null)
 * @param size    the size of the page to be returned (defaults to 10 if null)
 * @param sortBy  the property to sort by (can be null, default will be provided in toPageable())
 * @param sortDir the direction of the sort: "asc" or "desc" (defaults to "asc" if null)
 */
public record PaginationRequest(
        Integer page,
        Integer size,
        String sortBy,
        String sortDir
) {
    @JsonCreator
    public PaginationRequest(
            @JsonProperty("page") Integer page,
            @JsonProperty("size") Integer size,
            @JsonProperty("sortBy") String sortBy,
            @JsonProperty("sortDir") String sortDir
    ) {
        this.page = (page == null) ? 0 : page;
        this.size = (size == null) ? 10 : size;
        this.sortBy = sortBy; // Don't provide default here, let toPageable() handle it
        this.sortDir = (sortDir == null) ? "asc" : sortDir;
    }
    /**
     * Converts to Pageable with a default sortBy of "id" for backward compatibility.
     *
     * @return Pageable object
     * @deprecated Use toPageable(String defaultSortBy) instead to specify entity-appropriate column name
     */
    @SuppressWarnings("java:S1133") // Suppress "Do not forget to remove this deprecated code someday"
    @Deprecated(since = "1.0", forRemoval = true)
    public Pageable toPageable() {
        return toPageable("id");
    }
    /**
     * Converts to Pageable with a custom default sortBy column name.
     * This allows each entity to specify its appropriate primary key or default sort column.
     *
     * @param defaultSortBy the default column name to sort by if sortBy is null or blank
     * @return Pageable object
     */
    public Pageable toPageable(String defaultSortBy) {
        String effectiveSortBy = (sortBy == null || sortBy.isBlank()) ? defaultSortBy : sortBy;
        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(page, size, Sort.by(direction, effectiveSortBy));
    }
    /**
     * Creates a new PaginationRequest with entity-specific defaults.
     *
     * @param page page number
     * @param size page size
     * @param sortBy sort column (can be null)
     * @param sortDir sort direction
     * @param defaultSortBy default sort column if sortBy is null/blank
     * @return new PaginationRequest instance
     */
    public static PaginationRequest withDefaults(Integer page, Integer size, String sortBy, String sortDir, String defaultSortBy) {
        PaginationRequest request = new PaginationRequest(page, size, sortBy, sortDir);
        return new PaginationRequest(
                request.page(),
                request.size(),
                (request.sortBy() == null || request.sortBy().isBlank()) ? defaultSortBy : request.sortBy(),
                request.sortDir()
        );
    }
}