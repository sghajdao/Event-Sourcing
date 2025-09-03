package event_sourcing.commands.dto;

import event_sourcing.enums.AccountStatus;

public record UpdateAccountStatusRequestDTO(String accountId, AccountStatus status) {

}
