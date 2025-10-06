package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private UserDAO dao;        // мок
    private UserService service;

    @BeforeEach
    void setUp() {
        dao = mock(UserDAO.class);
        service = new UserService(dao);
    }

    @Test
    void create_ok_savesToDao_andReturnsSameInstance() {
        User created = service.create("Alice", "alice@example.com", 30);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(dao, times(1)).save(captor.capture());

        User saved = captor.getValue();
        assertEquals("Alice", saved.getName());
        assertEquals("alice@example.com", saved.getEmail());
        assertEquals(30, saved.getAge());
        // сервис возвращает тот же объект, который отправил в DAO
        assertSame(saved, created);
    }

    @Test
    void create_rejects_blankName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create("   ", "e@example.com", 10));
        verifyNoInteractions(dao);
    }

    @Test
    void create_rejects_blankEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create("Bob", "   ", 10));
        verifyNoInteractions(dao);
    }

    @Test
    void create_rejects_negativeAge() {
        assertThrows(IllegalArgumentException.class,
                () -> service.create("Bob", "b@example.com", -1));
        verifyNoInteractions(dao);
    }

    @Test
    void getById_delegates_toDao_andValidates() {
        User u = new User("X", "x@e.com", 1);
        when(dao.getById("id1")).thenReturn(u);

        User out = service.getById("id1");
        assertSame(u, out);
        verify(dao).getById("id1");

        assertThrows(IllegalArgumentException.class, () -> service.getById(" "));
        verifyNoMoreInteractions(dao);
    }

    @Test
    void list_delegates_toDao() {
        var list = List.of(new User("A","a@e.com",1), new User("B","b@e.com",2));
        when(dao.getAll()).thenReturn(list);

        List<User> out = service.list();
        assertEquals(2, out.size());
        verify(dao).getAll();
    }

    @Test
    void update_updatesFields_andCallsDao_whenFound() {
        User u = new User("Old", "old@e.com", 10);
        when(dao.getById("id1")).thenReturn(u);

        User res = service.update("id1", "New", "new@e.com", 11);
        assertNotNull(res);
        assertEquals("New", res.getName());
        assertEquals("new@e.com", res.getEmail());
        assertEquals(11, res.getAge());

        verify(dao).update(u);
    }

    @Test
    void update_returnsNull_whenNotFound() {
        when(dao.getById("missing")).thenReturn(null);

        User res = service.update("missing", "N", null, null);
        assertNull(res);
        verify(dao, never()).update(any());
    }

    @Test
    void update_throwsOnBlankId() {
        assertThrows(IllegalArgumentException.class,
                () -> service.update("  ", "N", null, null));
        verifyNoInteractions(dao);
    }

    @Test
    void delete_returnsTrue_whenFound_andCallsDao() {
        User u = new User("A","a@e.com",1);
        when(dao.getById("id1")).thenReturn(u);

        boolean ok = service.delete("id1");
        assertTrue(ok);
        verify(dao).delete(u);
    }

    @Test
    void delete_returnsFalse_whenNotFound() {
        when(dao.getById("none")).thenReturn(null);

        boolean ok = service.delete("none");
        assertFalse(ok);
        verify(dao, never()).delete(any());
    }

    @Test
    void delete_throwsOnBlankId() {
        assertThrows(IllegalArgumentException.class, () -> service.delete("  "));
        verifyNoInteractions(dao);
    }
}