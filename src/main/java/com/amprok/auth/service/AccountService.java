package com.amprok.auth.service;

import com.amprok.auth.model.Account;

/**
 * Port (inbound) use-case registrasi & login.
 * Controller hanya bergantung pada interface ini.
 */
public interface AccountService {

    void register(String email, String password);

    Account login(String email, String password);
}
