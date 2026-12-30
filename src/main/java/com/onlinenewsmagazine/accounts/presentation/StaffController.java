package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.accounts.application.command.BlockAccountCommand;
import com.onlinenewsmagazine.accounts.application.command.CreateStaffAccountCommand;
import com.onlinenewsmagazine.accounts.application.command.FindAccountByEmailQuery;
import com.onlinenewsmagazine.accounts.application.command.SetRolesCommand;
import com.onlinenewsmagazine.accounts.application.usecase.BlockAccountUseCase;
import com.onlinenewsmagazine.accounts.application.usecase.CreateStaffAccountUseCase;
import com.onlinenewsmagazine.accounts.application.usecase.FindAccountByEmailUseCase;
import com.onlinenewsmagazine.accounts.application.usecase.SetRolesUseCase;
import com.onlinenewsmagazine.accounts.domain.error.RolesNotValidException;
import com.onlinenewsmagazine.shared.AccountId;
import com.onlinenewsmagazine.shared.Actor;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** What an Administrator does with other people's accounts. */
@RestController
@RequestMapping("/v1/accounts")
class StaffController {

    private final CreateStaffAccountUseCase createStaffAccountUseCase;
    private final SetRolesUseCase setRolesUseCase;
    private final FindAccountByEmailUseCase findAccountByEmailUseCase;
    private final BlockAccountUseCase blockAccountUseCase;

    StaffController(
            CreateStaffAccountUseCase createStaffAccountUseCase,
            SetRolesUseCase setRolesUseCase,
            FindAccountByEmailUseCase findAccountByEmailUseCase,
            BlockAccountUseCase blockAccountUseCase) {
        this.createStaffAccountUseCase = createStaffAccountUseCase;
        this.setRolesUseCase = setRolesUseCase;
        this.findAccountByEmailUseCase = findAccountByEmailUseCase;
        this.blockAccountUseCase = blockAccountUseCase;
    }

    @GetMapping(params = "email")
    AccountResponse find(@RequestParam String email, Actor actor) {
        return AccountResponse.of(findAccountByEmailUseCase.execute(new FindAccountByEmailQuery(email, actor)));
    }

    @PostMapping("/staff")
    @ResponseStatus(HttpStatus.CREATED)
    AccountResponse createStaff(@RequestBody StaffAccountRequest request, Actor actor) {
        return AccountResponse.of(createStaffAccountUseCase.execute(
                new CreateStaffAccountCommand(request.email(), request.password(), request.roles(), actor)));
    }

    @PostMapping("/{accountId}/blocks")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void block(@PathVariable UUID accountId, @RequestBody BlockRequest request, Actor actor) {
        blockAccountUseCase.execute(new BlockAccountCommand(new AccountId(accountId), request.reason(), actor));
    }

    @PutMapping("/{accountId}/roles")
    AccountResponse setRoles(@PathVariable UUID accountId, @RequestBody RolesRequest request, Actor actor) {
        if (request.roles() == null) {
            throw new RolesNotValidException("Say which roles the person holds; an empty list takes all away.");
        }
        return AccountResponse.of(
                setRolesUseCase.execute(new SetRolesCommand(new AccountId(accountId), request.roles(), actor)));
    }
}
