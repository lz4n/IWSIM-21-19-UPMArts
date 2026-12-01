package org.iwsim21_19.usersManager.logic.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.iwsim21_19.app.session.AuthSession;
import org.iwsim21_19.usersManager.logic.exceptions.InvalidUserFieldException;
import org.iwsim21_19.usersManager.logic.exceptions.UserControllerException;
import org.iwsim21_19.usersManager.logic.exceptions.UserNotFoundException;
import org.iwsim21_19.usersManager.logic.model.*;
import org.iwsim21_19.usersManager.logic.controller.services.nickService.INickService;
import org.iwsim21_19.usersManager.logic.controller.services.passwordService.IPasswordService;
import org.iwsim21_19.usersManager.logic.controller.services.upmAuthenticator.IUPMAuthenticator;
import org.iwsim21_19.usersManager.persistance.IUserDataAccess;
import org.iwsim21_19.usersManager.persistance.exception.UserNotFoundPersistenceException;
import org.iwsim21_19.usersManager.persistance.exception.UserPersistenceException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class UserControllerTest {

    private UserController userController;
    private Map<String, String> testData;

    private IUserDataAccess mockDataAccess;
    private IUPMAuthenticator mockAuthenticator;
    private IPasswordService mockPasswordService;
    private INickService mockNickService;

    private Map<String, String> authResponse;
    private List<User> simulatedDatabase;
    private boolean forcePersistenceError;
    private boolean forceUserNotFoundError;

    @BeforeEach
    public void setUp() {
        testData = new HashMap<>();
        testData.put("id", "1");
        testData.put("nick", "pepe123");
        testData.put("password", "PasswordSegura123");
        testData.put("name", "Pepe");
        testData.put("email", "pepe@upm.es");
        testData.put("dni", "12345678A");
        testData.put("creditCard", "1111222233334444");
        testData.put("iban", "ES2100001111222233334444");

        authResponse = new HashMap<>();
        authResponse.put("upm_id", "alumno_id_99");
        authResponse.put("email", "pepe@upm.es");
        authResponse.put("role", "ALUMNO");

        simulatedDatabase = new ArrayList<>();
        forcePersistenceError = false;
        forceUserNotFoundError = false;

        mockDataAccess = new IUserDataAccess() {
            @Override
            public void create(User user) throws UserPersistenceException {
                if (forcePersistenceError) throw new UserPersistenceException("Error");
                simulatedDatabase.add(user);
            }
            @Override
            public User read(long id) throws UserPersistenceException {
                if (forceUserNotFoundError) throw new UserNotFoundPersistenceException("No existe");
                if (forcePersistenceError) throw new UserPersistenceException("Error");

                Participant p = new Participant("mockUser", "Mock", "mock@upm.es", "hash", "1X", "44");
                p.setId(id);
                return p;
            }

            @Override
            public boolean existsId(long id) {
                return false;
            }

            @Override
            public List<User> readAll() throws UserPersistenceException {
                if (forcePersistenceError) throw new UserPersistenceException("Error");
                return simulatedDatabase;
            }
            @Override
            public void update(User user) throws UserPersistenceException {
                if (forcePersistenceError) throw new UserPersistenceException("Error");
            }
            @Override
            public void delete(long id) throws UserPersistenceException {
                if (forceUserNotFoundError) throw new UserNotFoundPersistenceException("No existe");
                if (forcePersistenceError) throw new UserPersistenceException("Error");
            }
        };

        mockAuthenticator = () -> authResponse;

        mockPasswordService = new IPasswordService() {
            @Override public String hash(String pass) { return "hashed_" + pass; }
            @Override public boolean verifyHash(String pass, String hash) { return hash.equals("hashed_" + pass); }
        };

        mockNickService = nick -> nick.equals("admin") || nick.equals("root");

        userController = new UserController(mockDataAccess, mockAuthenticator, mockPasswordService, mockNickService);
    }

    @Test
    public void testCreateUPMParticipant_Success_Alumno() {
        authResponse.put("role", "ALUMNO");
        assertDoesNotThrow(() -> userController.createUPMParticipant(testData));
        assertEquals(1, simulatedDatabase.size());
    }

    @Test
    public void testCreateUPMParticipant_Success_Staff() {
        authResponse.put("role", "PDI");
        assertDoesNotThrow(() -> userController.createUPMParticipant(testData));
        assertEquals(1, simulatedDatabase.size());
    }

    @Test
    public void testCreateUPMParticipant_InvalidNick_ThrowsException() {
        testData.put("nick", "abc");
        assertThrows(InvalidUserFieldException.class, () -> userController.createUPMParticipant(testData));
    }

    @Test
    public void testCreateUPMParticipant_PersistenceError_ThrowsException() {
        forcePersistenceError = true;
        assertThrows(UserControllerException.class, () -> userController.createUPMParticipant(testData));
    }

    @Test
    public void testCreateParticipant_Success() {
        assertDoesNotThrow(() -> userController.createParticipant(testData));
        assertEquals(1, simulatedDatabase.size());
    }

    @Test
    public void testCreateParticipant_NullData_ThrowsException() {
        assertThrows(UserControllerException.class, () -> userController.createParticipant(null));
    }

    @Test
    public void testCreateInstructor_Success() {
        assertDoesNotThrow(() -> userController.createInstructor(testData));
        assertEquals(1, simulatedDatabase.size());
    }

    @Test
    public void testVerifyUser_SuccessfulLogin() {
        Participant p = new Participant("userTest", "Juan", "juan@upm.es", "hashed_Secret123456", "1X", "44");
        simulatedDatabase.add(p);
        AuthSession session = userController.verifyUser("juan@upm.es", "Secret123456");
        assertNotNull(session);
    }

    @Test
    public void testVerifyUser_WrongPassword_ReturnsEmptySession() {
        Participant p = new Participant("userTest", "Juan", "juan@upm.es", "hashed_Secret123456", "1X", "44");
        simulatedDatabase.add(p);
        AuthSession session = userController.verifyUser("juan@upm.es", "ClaveErronea");
        assertEquals(0, session.getUserId());
    }

    @Test
    public void testGetUser_Success() {
        User user = userController.getUser(1L);
        assertNotNull(user);
        assertEquals(1L, user.getId());
    }

    @Test
    public void testGetUser_NotFound_ThrowsException() {
        forceUserNotFoundError = true;
        assertThrows(UserNotFoundException.class, () -> userController.getUser(99L));
    }

    @Test
    public void testGetAllUsers_Success() {
        assertDoesNotThrow(() -> userController.getAllUsers());
    }

    @Test
    public void testDeleteUser_Success() {
        User deleted = userController.deleteUser(1L);
        assertNotNull(deleted);
    }

    @Test
    public void testDeleteUser_NotFound_ThrowsException() {
        forceUserNotFoundError = true;
        assertThrows(UserNotFoundException.class, () -> userController.deleteUser(99L));
    }

    @Test
    public void testUpdateUser_NullData_ThrowsException() {
        assertThrows(UserControllerException.class, () -> userController.updateUser(null));
    }

    @Test
    public void testUpdateUser_Success_UpdateFields() {
        Map<String, String> updateData = new HashMap<>();
        updateData.put("id", "1");
        updateData.put("name", "Nombre Editado");
        updateData.put("nick", "nuevoNick12");
        updateData.put("password", "NuevaPasswordSegura123");

        assertDoesNotThrow(() -> userController.updateUser(updateData));
    }

    @Test
    public void testUpdateUser_InvalidIdFormat_ThrowsException() {
        Map<String, String> updateData = new HashMap<>();
        updateData.put("id", "esto_no_es_un_numero");
        assertThrows(UserControllerException.class, () -> userController.updateUser(updateData));
    }

    @Test
    public void testCreateUPMParticipant_Success_Staff_PAS() {
        authResponse.put("role", "PAS");
        assertDoesNotThrow(() -> userController.createUPMParticipant(testData));
        assertEquals(1, simulatedDatabase.size());
        assertTrue(simulatedDatabase.get(0) instanceof UPMStaff);
    }

    @Test
    public void testCreateUPMParticipant_UnknownRole_ThrowsException() {
        authResponse.put("role", "ROL_INVENTADO_O_EXTERNO");
        assertThrows(UserControllerException.class, () -> userController.createUPMParticipant(testData));
    }

    @Test
    public void testCreateParticipant_InvalidPassword_ThrowsException() {
        testData.put("password", "123");
        assertThrows(InvalidUserFieldException.class, () -> userController.createParticipant(testData));
    }

    @Test
    public void testUpdateUser_Success_WithEmail() {
        Map<String, String> updateData = new HashMap<>();
        updateData.put("id", "1");
        updateData.put("email", "nuevo_email@upm.es");

        assertDoesNotThrow(() -> userController.updateUser(updateData));
    }

    @Test
    public void testUpdateUser_InvalidNickFormat_ThrowsException() {
        Map<String, String> updateData = new HashMap<>();
        updateData.put("id", "1");
        updateData.put("nick", "sol");

        assertThrows(InvalidUserFieldException.class, () -> userController.updateUser(updateData));
    }

    @Test
    public void testCreateUPMParticipant_NickTooLong_ThrowsException() {
        testData.put("nick", "unNickDeTrece");
        assertThrows(InvalidUserFieldException.class, () -> userController.createUPMParticipant(testData));
    }

    @Test
    public void testCreateUPMParticipant_NickWithSpecialCharacters_ThrowsException() {
        testData.put("nick", "juan.1");
        assertThrows(InvalidUserFieldException.class, () -> userController.createUPMParticipant(testData));
    }

    @Test
    public void testCreateUPMParticipant_PasswordNoLowercase_ThrowsException() {
        testData.put("password", "TODOMAYUSCULAS12");
        assertThrows(InvalidUserFieldException.class, () -> userController.createUPMParticipant(testData));
    }

    @Test
    public void testCreateInstructor_WeakPassword_ThrowsException() {
        testData.put("password", "debil");
        assertThrows(InvalidUserFieldException.class, () -> userController.createInstructor(testData));
    }

    @Test
    public void testVerifyUser_EmailNotFound_ReturnsEmptySession() {
        Participant p = new Participant("userTest", "Juan", "juan@upm.es", "hashed_Secret123456", "1X", "44");
        simulatedDatabase.add(p);

        AuthSession session = userController.verifyUser("inexistente@upm.es", "Cualquiera123");
        assertEquals(0, session.getUserId());
        assertNull(session.getSessionrRole());
    }

    @Test
    public void testCreateInstructor_NullData_ThrowsException() {
        assertThrows(UserControllerException.class, () -> userController.createInstructor(null));
    }

    @Test
    public void testCreateUPMParticipant_ForbiddenNick_ThrowsException() {
        testData.put("nick", "root");
        assertThrows(InvalidUserFieldException.class, () -> userController.createUPMParticipant(testData));
    }

    @Test
    public void testDeleteUser_InvalidBoundaryId_ThrowsException() {
        forceUserNotFoundError = true;
        long idFronteraInvalido = 0L;
        assertThrows(UserNotFoundException.class, () -> userController.deleteUser(idFronteraInvalido));
    }

    @Test
    public void testCreateParticipant_PersistenceError_ThrowsException() {
        forcePersistenceError = true;
        assertThrows(UserControllerException.class, () -> userController.createParticipant(testData));
    }

    @Test
    public void testCreateInstructor_PersistenceError_ThrowsException() {
        forcePersistenceError = true;
        assertThrows(UserControllerException.class, () -> userController.createInstructor(testData));
    }

    // =========================================================================
    // 🚀 NUEVOS CASOS DE PRUEBA ASOCIADOS A LAS ÚLTIMAS ENTRADAS DE LÓGICA
    // =========================================================================

    @Test
    public void testCreateParticipant_InvalidEmailFormat_ThrowsException() {
        // Caja Negra: Sintaxis incorrecta que viola USER_EMAIL_FORMAT
        testData.put("email", "carlos_gmail.com");
        assertThrows(InvalidUserFieldException.class, () -> userController.createParticipant(testData));
    }

    @Test
    public void testCreateParticipant_DuplicateEmail_ThrowsException() {
        // Caja Blanca: Provoca que el bucle for detecte coincidencia de email existente
        Participant usuarioExistente = new Participant("antonio", "Antonio", "pepe@upm.es", "hash", "2X", "55");
        simulatedDatabase.add(usuarioExistente);

        assertThrows(InvalidUserFieldException.class, () -> userController.createParticipant(testData));
    }

    @Test
    public void testCreateParticipant_NullName_ThrowsException() {
        // Caja Negra / Blanca: name nulo
        testData.put("name", null);
        assertThrows(InvalidUserFieldException.class, () -> userController.createParticipant(testData));
    }

    @Test
    public void testCreateParticipant_BlankName_ThrowsException() {
        // Caja Negra (Frontera): Cadena vacía con espacios
        testData.put("name", "    ");
        assertThrows(InvalidUserFieldException.class, () -> userController.createParticipant(testData));
    }

    @Test
    public void testUpdateUser_DuplicateEmail_ThrowsException() {
        // Caja Blanca: Verifica que updateUser también valide la unicidad del email al editar
        Participant usuarioExistente = new Participant("antonio", "Antonio", "duplicado@upm.es", "hash", "2X", "55");
        simulatedDatabase.add(usuarioExistente);

        Map<String, String> updateData = new HashMap<>();
        updateData.put("id", "1");
        updateData.put("email", "duplicado@upm.es");

        assertThrows(InvalidUserFieldException.class, () -> userController.updateUser(updateData));
    }

    @Test
    public void testUpdateUser_BlankName_ThrowsException() {
        // Caja Blanca: Comprueba que el validador salta dentro del flujo condicional del update
        Map<String, String> updateData = new HashMap<>();
        updateData.put("id", "1");
        updateData.put("name", "");

        assertThrows(InvalidUserFieldException.class, () -> userController.updateUser(updateData));
    }

    @Test
    public void testUpdateUser_MissingIdInMap_ThrowsException() {
        // Caja Negra: Error estructural de control en la entrada del mapa
        Map<String, String> updateData = new HashMap<>();
        updateData.put("name", "Luis");

        assertThrows(UserControllerException.class, () -> userController.updateUser(updateData));
    }
}