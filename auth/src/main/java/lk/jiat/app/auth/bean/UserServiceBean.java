package lk.jiat.app.auth.bean;

import lk.jiat.app.core.model.User;
import lk.jiat.app.core.model.UserType;
import lk.jiat.app.core.model.Status;
import lk.jiat.app.core.service.UserService;
import lk.jiat.app.core.exception.BankingException;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.NoResultException;
import jakarta.persistence.NonUniqueResultException;
import jakarta.annotation.security.RolesAllowed;
import jakarta.annotation.security.PermitAll;


import java.util.List;

import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import lk.jiat.app.process.interceptor.SecureOperation;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class UserServiceBean implements UserService {

    @PersistenceContext(unitName = "BankPU")
    private EntityManager em;


    @PermitAll
    @Override
    public User registerUser(User user) throws BankingException {
        if (user == null || user.getEmail() == null || user.getPassword() == null) {
            throw new BankingException("User, email, or password cannot be null.");
        }
        try {
            User existingUser = findUserByEmail(user.getEmail());
            if (existingUser != null) {
                throw new BankingException("User with email " + user.getEmail() + " already exists.");
            }

            user.setStatus(Status.ACTIVE);

            em.persist(user);
            em.flush();

            System.out.println("User registered successfully: " + user.getEmail());
            return user;
        } catch (BankingException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BankingException("Failed to register user: " + e.getMessage(), e);
        }
    }

    @PermitAll
    @Override
    public User authenticateUser(String email, String password) throws BankingException {
        if (email == null || password == null) {
            throw new BankingException("Email and password cannot be null.");
        }
        try {

            User user = em.createNamedQuery("User.findByEmailAndPassword", User.class)
                    .setParameter("email", email)
                    .setParameter("password", password)
                    .getSingleResult();

            if (user.getStatus() != Status.ACTIVE) {
                throw new BankingException("Account is not active. Current status: " + user.getStatus());
            }

            System.out.println("User authenticated successfully: " + user.getEmail());
            return user;
        } catch (NoResultException e) {
            throw new BankingException("Invalid email or password.");
        } catch (Exception e) {
            e.printStackTrace();
            throw new BankingException("Authentication failed: " + e.getMessage(), e);
        }
    }

    @PermitAll
    @Override
    public User findUserByEmail(String email) {
        try {
            return em.createNamedQuery("User.findByEmail", User.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } catch (NonUniqueResultException e) {
            System.err.println("CRITICAL ERROR: Duplicate email found in DB: " + email);
            return null;
        }
    }

    @RolesAllowed({"ADMIN", "TELLER", "USER"})
    @Override
    public User findUserById(int userId) {
        return em.find(User.class, userId);
    }

    @RolesAllowed({"ADMIN", "TELLER", "USER"})
    @SecureOperation
    @Override
    public User updateUser(User user) throws BankingException {
        if (user == null || user.getId() == 0) {
            throw new BankingException("User object with ID is required for update.");
        }
        try {
            User existingUser = em.find(User.class, user.getId());
            if (existingUser == null) {
                throw new BankingException("User with ID " + user.getId() + " not found for update.");
            }

            if (user.getPassword() == null) {
                user.setPassword(existingUser.getPassword());
            }

            User updatedUser = em.merge(user);
            System.out.println("User updated successfully: " + updatedUser.getEmail());
            return updatedUser;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BankingException("Failed to update user: " + e.getMessage(), e);
        }
    }

    @RolesAllowed("ADMIN")
    @Override
    public void deactivateUser(String userEmail) throws BankingException {
        User user = findUserByEmail(userEmail);
        if (user == null) {
            throw new BankingException("User with email " + userEmail + " not found.");
        }
        if (user.getStatus() == Status.INACTIVE || user.getStatus() == Status.BLOCKED) {
            throw new BankingException("User account is already inactive or blocked.");
        }
        user.setStatus(Status.INACTIVE);
        em.merge(user);
        System.out.println("User account deactivated: " + user.getEmail());
    }

    @RolesAllowed("ADMIN")
    @Override
    public void activateUser(String userEmail) throws BankingException {
        User user = findUserByEmail(userEmail);
        if (user == null) {
            throw new BankingException("User with email " + userEmail + " not found.");
        }
        if (user.getStatus() == Status.ACTIVE) {
            throw new BankingException("User account is already active.");
        }
        user.setStatus(Status.ACTIVE);
        em.merge(user);
        System.out.println("User account activated: " + user.getEmail());
    }

    @RolesAllowed({"ADMIN", "TELLER"})
    @Override
    public List<User> getUsersByType(UserType userType) {
        return em.createQuery("SELECT u FROM User u WHERE u.userType = :userType", User.class)
                .setParameter("userType", userType)
                .getResultList();
    }

    @PermitAll
    @Override
    public boolean validate(String email, String password) {
        try {
            authenticateUser(email, password);
            return true;
        } catch (BankingException e) {
            System.out.println("Validation failed for " + email + ": " + e.getMessage());
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Unexpected error during validation for " + email + ": " + e.getMessage());
            return false;
        }
    }


}
