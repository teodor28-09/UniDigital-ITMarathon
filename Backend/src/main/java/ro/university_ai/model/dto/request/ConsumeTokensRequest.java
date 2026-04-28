package ro.university_ai.model.dto.request;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
public record ConsumeTokensRequest(
        @NotEmpty @Valid List<ActivityEntry> activities
) {
    public record ActivityEntry(
            @NotNull UUID activityTypeId,
            @NotNull @Min(1) Integer quantity
    ) {}
}
