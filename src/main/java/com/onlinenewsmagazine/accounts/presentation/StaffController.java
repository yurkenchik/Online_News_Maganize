package com.onlinenewsmagazine.accounts.presentation;

import com.onlinenewsmagazine.accounts.application.result.AccountView;
import com.onlinenewsmagazine.accounts.application.usecase.BlockAccount;
import com.onlinenewsmagazine.accounts.application.usecase.CreateStaffAccount;
import com.onlinenewsmagazine.accounts.application.usecase.FindAccountByEmail;
import com.onlinenewsmagazine.accounts.application.usecase.SetRoles;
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

    private final CreateStaffAccount createStaffAccount;
    private final SetRoles setRoles;
    private final FindAccountByEmail findAccountByEmail;
    private final BlockAccount blockAccount;

    StaffController(
            CreateStaffAccount createStaffAccount,
            SetRoles setRoles,
            FindAccountByEmail findAccountByEmail,
            BlockAccount blockAccount) {
        this.createStaffAccount = createStaffAccount;
        this.setRoles = setRoles;
        this.findAccountByEmail = findAccountByEmail;
        this.blockAccount = blockAccount;
    }

    @GetMapping(params = "email")
    AccountView find(@RequestParam String email, Actor actor) {
        return findAccountByEmail.execute(email, actor);
    }

    @PostMapping("/staff")
    @ResponseStatus(HttpStatus.CREATED)
    AccountView createStaff(@RequestBody StaffAccountRequest request, Actor actor) {
        return createStaffAccount.execute(request.email(), request.password(), request.roles(), actor);
    }

    @PostMapping("/{accountId}/blocks")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void block(@PathVariable UUID accountId, @RequestBody BlockRequest request, Actor actor) {
        blockAccount.execute(new AccountId(accountId), request.reason(), actor);
    }

    @PutMapping("/{accountId}/roles")
    AccountView setRoles(@PathVariable UUID accountId, @RequestBody RolesRequest request, Actor actor) {
        if (request.roles() == null) {
            throw new RolesNotValidException("Say which roles the person holds; an empty list takes all away.");
        }
        return setRoles.execute(new AccountId(accountId), request.roles(), actor);
    }
}
