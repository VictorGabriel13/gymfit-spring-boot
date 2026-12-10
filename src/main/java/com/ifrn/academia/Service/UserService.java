package com.ifrn.academia.Service;

import com.ifrn.academia.Models.SubscriptionModel;
import com.ifrn.academia.Models.UserModel;
import com.ifrn.academia.Repositories.PlanRepository;
import com.ifrn.academia.Repositories.SubscriptionRepository;
import com.ifrn.academia.Repositories.UserRepository;
import com.ifrn.academia.dto.RegisterRequest;
import com.ifrn.academia.entities.Goal;
import com.ifrn.academia.entities.RoleUser;
import com.ifrn.academia.entities.SubscriptionStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PlanRepository planRepository,
                       SubscriptionRepository subscriptionRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserModel register(RegisterRequest form) {
        if (isBlank(form.getName()) || isBlank(form.getEmail()) || isBlank(form.getTelephone())
                || isBlank(form.getCpf()) || isBlank(form.getPassword())
                || form.getDateOfBirth() == null) {
            throw new IllegalArgumentException("Preencha todos os campos.");
        }
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new IllegalArgumentException("As senhas não conferem.");
        }

        String email = form.getEmail().trim();
        String cpf = form.getCpf().replaceAll("\\D", "");
        String telephone = form.getTelephone().replaceAll("\\D", "");

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }
        if (userRepository.existsByCpf(cpf)) {
            throw new IllegalArgumentException("CPF já cadastrado.");
        }

        UserModel user = new UserModel();
        user.setName(form.getName().trim());
        user.setEmail(email);
        user.setCpf(cpf);
        user.setTelephone(telephone);
        user.setDateOfBirth(form.getDateOfBirth());
        user.setGoal(parseGoal(form.getGoal()));
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(RoleUser.STUDENT);   // sempre aluno, nunca vem do formulário
        userRepository.save(user);

        // A assinatura começa PENDENTE até o pagamento ser confirmado.
        // Se o plano ainda não existir no banco, o usuário é criado sem assinatura.
        planRepository.findByName(form.getPlan()).ifPresent(plan -> {
            SubscriptionModel subscription = new SubscriptionModel();
            subscription.setUser(user);
            subscription.setPlan(plan);
            subscription.setStartDate(LocalDate.now());
            subscription.setStatus(SubscriptionStatus.PENDING);
            subscriptionRepository.save(subscription);
        });

        return user;
    }

    private Goal parseGoal(String value) {
        try {
            return Goal.valueOf(value);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Selecione um objetivo válido.");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}