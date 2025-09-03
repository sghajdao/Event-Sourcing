package event_sourcing.commands.aggregates;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import event_sourcing.commands.commands.AddAccountCommand;
import event_sourcing.commands.commands.CreditAccountCommand;
import event_sourcing.commands.commands.DebitAccountCommand;
import event_sourcing.commands.commands.UpdateAccountStatusCommand;
import event_sourcing.enums.AccountStatus;
import event_sourcing.events.AccountActivatedEvent;
import event_sourcing.events.AccountCreatedEvent;
import event_sourcing.events.AccountCreditedEvent;
import event_sourcing.events.AccountDebitedEvent;
import event_sourcing.events.AccountStatusUpdatedEvent;

@Aggregate
public class AccountAggregate {
    @AggregateIdentifier
    private String accountId;
    private double balance;
    private AccountStatus status;

    public AccountAggregate() {}

    @CommandHandler
    public AccountAggregate(AddAccountCommand command) throws IllegalAccessException {
        if (command.getInitialBalance() <= 0) throw new IllegalAccessException("Balance must be positive");
        AggregateLifecycle.apply(new AccountCreatedEvent(
            command.getId(),
            command.getInitialBalance(),
            AccountStatus.CREATED,
            command.getCurrency()
        ));
        AggregateLifecycle.apply(new AccountActivatedEvent(
            command.getId(),
            AccountStatus.ACTIVATED
        ));
    }

    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        this.accountId = event.getAccountId();
        this.balance = event.getInitialBalance();
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(AccountActivatedEvent event) {
        this.accountId = event.getAccountId();
        this.status = event.getStatus();
    }

    @CommandHandler
    public void handle(CreditAccountCommand command) throws IllegalAccessException {
        if (!status.equals(AccountStatus.ACTIVATED)) throw new RuntimeException("The account");
        if (command.getAmount() <= 0) throw new IllegalAccessException("Amount must be positive");
        AggregateLifecycle.apply(new AccountCreditedEvent(
            command.getId(),
            command.getAmount(),
            command.getCurrency()
        ));
    }

    @EventSourcingHandler
    public void on(AccountCreditedEvent event) {
        this.accountId = event.getAccountId();
        this.balance = this.balance + event.getAmount();
    }

    @CommandHandler
    public void handle(DebitAccountCommand command) throws IllegalAccessException {
        if (!status.equals(AccountStatus.ACTIVATED)) throw new RuntimeException("The account is not Activated");
        System.out.println(balance);
        if (balance < command.getAmount()) throw new IllegalAccessException("Balance is not sufficient");
        if (command.getAmount() <= 0) throw new IllegalAccessException("Amount must be positive");
        AggregateLifecycle.apply(new AccountDebitedEvent(
            command.getId(),
            command.getAmount(),
            command.getCurrency()
        ));
    }

    @EventSourcingHandler
    public void on(AccountDebitedEvent event) {
        this.accountId = event.getAccountId();
        this.balance = this.balance - event.getAmount();
    }

    @CommandHandler
    public void handle(UpdateAccountStatusCommand command) throws IllegalAccessException {
        if (command.getStatus() == status) throw new RuntimeException("This account is already " + command.getStatus());
        AggregateLifecycle.apply(new AccountStatusUpdatedEvent(
            command.getId(),
            command.getStatus()
        ));
    }

    @EventSourcingHandler
    public void on(AccountStatusUpdatedEvent event) {
        this.accountId = event.getAccountId();
        this.status = event.getStatus();
    }
}
