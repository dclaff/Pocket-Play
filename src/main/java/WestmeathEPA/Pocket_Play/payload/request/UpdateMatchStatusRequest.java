package WestmeathEPA.Pocket_Play.payload.request;

import WestmeathEPA.Pocket_Play.enums.MatchStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateMatchStatusRequest {

    @NotNull(message = "Match status cannot be null.")
    private MatchStatus status;
}