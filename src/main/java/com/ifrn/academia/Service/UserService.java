package com.ifrn.academia.Service;

import com.ifrn.academia.Models.UserModel;
import com.ifrn.academia.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public void cadastrar(UserModel user) {
        if (user.getPassword() == null || user.getPassword().length() < 8) {
            throw new IllegalArgumentException("A senha deve ter no mínimo 8 caracteres");
        }
        userRepository.save(user);

    }
}
