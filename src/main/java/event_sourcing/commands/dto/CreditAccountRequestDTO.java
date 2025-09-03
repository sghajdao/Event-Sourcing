package event_sourcing.commands.dto;

public record CreditAccountRequestDTO(String accountId, double amount, String currency) {

}
