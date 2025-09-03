package event_sourcing.commands.controllers;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import event_sourcing.commands.commands.AddAccountCommand;
import event_sourcing.commands.commands.CreditAccountCommand;
import event_sourcing.commands.commands.DebitAccountCommand;
import event_sourcing.commands.commands.UpdateAccountStatusCommand;
import event_sourcing.commands.dto.AddNewAccountRequestDTO;
import event_sourcing.commands.dto.CreditAccountRequestDTO;
import event_sourcing.commands.dto.DebitAccountRequestDTO;
import event_sourcing.commands.dto.UpdateAccountStatusRequestDTO;

@RestController
@RequestMapping("/commands/account")
public class AccountCommandController {
    @Autowired
    private CommandGateway commandGateway;
    @Autowired
    private EventStore eventStore;

    @PostMapping("/add")
    private CompletableFuture<String> addNewAccount(@RequestBody AddNewAccountRequestDTO request) {
        System.out.println(request);
        CompletableFuture<String> response = commandGateway.send(new AddAccountCommand(
            UUID.randomUUID().toString(),
            request.getInitialBalance(),
            request.getCurrency()
        ));
        return response;
    }

    @PostMapping("/credit")
    private CompletableFuture<String> creditNewAccount(@RequestBody CreditAccountRequestDTO request) {
        System.out.println(request);
        CompletableFuture<String> response = commandGateway.send(new CreditAccountCommand(
            request.accountId(),
            request.amount(),
            request.currency()
        ));
        return response;
    }

    @PostMapping("/debit")
    private CompletableFuture<String> debitAccount(@RequestBody DebitAccountRequestDTO request) {
        System.out.println(request);
        CompletableFuture<String> response = commandGateway.send(new DebitAccountCommand(
            request.accountId(),
            request.amount(),
            request.currency()
        ));
        return response;
    }

    @PutMapping("/updateStatus")
    private CompletableFuture<String> updateStatus(@RequestBody UpdateAccountStatusRequestDTO request) {
        System.out.println(request);
        CompletableFuture<String> response = commandGateway.send(new UpdateAccountStatusCommand(
            request.accountId(),
            request.status()
        ));
        return response;
    }

    @GetMapping("/events/{accountId}")
    private Stream eventStore(@PathVariable String accountId) {
        return eventStore.readEvents(accountId).asStream();
    }
}
