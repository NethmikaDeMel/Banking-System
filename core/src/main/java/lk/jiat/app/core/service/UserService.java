package lk.jiat.app.core.service;

import jakarta.ejb.Local;
import lk.jiat.app.core.exception.BankingException;
import lk.jiat.app.core.model.User;
import lk.jiat.app.core.model.UserType;

import java.util.List;

@Local
public interface UserService {
    User registerUser(User user) throws BankingException;

    User authenticateUser(String email, String password) throws BankingException;

    User findUserByEmail(String email);

    User findUserById(int userId);

    User updateUser(User user) throws BankingException;

    void deactivateUser(String userEmail) throws BankingException;

    void activateUser(String userEmail) throws BankingException;

    List<User> getUsersByType(UserType userType);

//    void changePassword(int userId, String oldPassword, String newPassword);

//    void sendVerificationCode(String email);

    boolean validate(String email, String code);
}
