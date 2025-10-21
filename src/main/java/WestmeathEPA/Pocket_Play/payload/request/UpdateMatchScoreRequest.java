package WestmeathEPA.Pocket_Play.payload.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateMatchScoreRequest {

    @NotNull(message = "Player one's score cannot be null.")
    @Min(value = 0, message = "Score cannot be negative.")
    private Integer scorePlayerOne;

    @NotNull(message = "Player two's score cannot be null.")
    @Min(value = 0, message = "Score cannot be negative.")
    private Integer scorePlayerTwo;
}