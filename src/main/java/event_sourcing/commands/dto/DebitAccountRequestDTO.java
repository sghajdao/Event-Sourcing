package event_sourcing.commands.dto;

public record DebitAccountRequestDTO(String accountId, double amount, String currency) {

}
