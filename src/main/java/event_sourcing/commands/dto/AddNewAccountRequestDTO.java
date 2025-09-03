package event_sourcing.commands.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AddNewAccountRequestDTO {
    private double initialBalance;
    private String currency;
}
