package event_sourcing.commands.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import event_sourcing.enums.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UpdateAccountStatusCommand {
    @TargetAggregateIdentifier
    private String id;
    private AccountStatus status;
}
