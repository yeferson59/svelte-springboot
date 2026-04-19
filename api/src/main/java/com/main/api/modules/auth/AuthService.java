package com.main.api.modules.auth;

import com.main.api.modules.auth.dtos.LoginDTO;
import com.main.api.modules.auth.dtos.RegisterDTO;
import com.main.api.modules.auth.entities.Account;
import com.main.api.modules.auth.entities.Session;
import com.main.api.modules.users.RoleRepository;
import com.main.api.modules.users.UserRepository;
import com.main.api.modules.users.entities.Role;
import com.main.api.modules.users.entities.User;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

  private static final String LOCAL_PROVIDER = "credentials";
  private static final Long LOCAL_ACCOUNT_ID = 0L;
  private static final int SESSION_HOURS = 24;

  private final SessionRepository sessionRepository;
  private final AccountRepository accountRepository;
  private final UserRepository userRepository;
  private final RoleRepository roleRepository;
  private final PasswordEncoder passwordEncoder;

  public AuthService(
    SessionRepository sessionRepository,
    AccountRepository accountRepository,
    UserRepository userRepository,
    RoleRepository roleRepository,
    PasswordEncoder passwordEncoder
  ) {
    this.sessionRepository = sessionRepository;
    this.accountRepository = accountRepository;
    this.userRepository = userRepository;
    this.roleRepository = roleRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public Session register(RegisterDTO dto) {
    String email = this.normalizeEmail(dto.getEmail());

    User existingUser = userRepository.findByEmail(email);
    if (existingUser != null) {
      throw new ResponseStatusException(
        HttpStatus.CONFLICT,
        "El email ya está registrado"
      );
    }

    Role defaultRole = roleRepository
      .findAll()
      .stream()
      .findFirst()
      .orElseThrow(() ->
        new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "No existe un rol por defecto. Crea al menos un rol."
        )
      );

    User user = new User(dto.getName(), email, defaultRole);
    User savedUser = userRepository.save(user);

    Date now = new Date();
    Account account = new Account(
      savedUser,
      LOCAL_ACCOUNT_ID,
      LOCAL_PROVIDER,
      "local",
      now
    );
    account.setPassword(passwordEncoder.encode(dto.getPassword()));
    account.setUpdatedAt(now);
    account.setCreatedAt(now);
    accountRepository.save(account);

    Session session = new Session(
      savedUser,
      UUID.randomUUID().toString(),
      this.plusHours(now, SESSION_HOURS),
      null,
      "local"
    );
    session.setUpdatedAt(now);
    session.setCreatedAt(now);

    return sessionRepository.save(session);
  }

  public Session login(LoginDTO dto) {
    String email = normalizeEmail(dto.getEmail());

    Optional<Account> accountOpt =
      accountRepository.findByUserEmailAndProviderId(email, LOCAL_PROVIDER);

    Account account = accountOpt.orElseThrow(() ->
      new ResponseStatusException(
        HttpStatus.UNAUTHORIZED,
        "Credenciales inválidas"
      )
    );

    String rawPassword = dto.getPassword();
    String hashedPassword = account.getPassword();

    if (
      hashedPassword == null ||
      !passwordEncoder.matches(rawPassword, hashedPassword)
    ) {
      throw new ResponseStatusException(
        HttpStatus.UNAUTHORIZED,
        "Credenciales inválidas"
      );
    }

    Date now = new Date();
    Session session = new Session(
      account.getUser(),
      UUID.randomUUID().toString(),
      this.plusHours(now, SESSION_HOURS),
      null,
      "local"
    );
    session.setUpdatedAt(now);
    session.setCreatedAt(now);

    return sessionRepository.save(session);
  }

  private String normalizeEmail(String email) {
    if (email == null) {
      return "";
    }
    return email.trim().toLowerCase();
  }

  private Date plusHours(Date date, int hours) {
    return new Date(date.getTime() + (hours * 60L * 60L * 1000L));
  }
}
