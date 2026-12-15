package cl.duoc.equipo10.edusocial.dao;

import cl.duoc.equipo10.edusocial.model.Matricula;

import java.util.List;

public interface MatriculaDAO {

    List<Matricula> obtenerTodos() throws PersistenciaException;

    void insertar(Matricula matricula) throws PersistenciaException;

    void actualizar(Matricula matricula) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;

}
