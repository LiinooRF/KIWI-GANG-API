package com.duoc.kiwiapi.Service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.duoc.kiwiapi.Repository.ProductoRepository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.duoc.kiwiapi.Model.CategoriaModel;
import com.duoc.kiwiapi.Repository.CategoriaRepository;

@Service
public class CategoriaService {

    // spring entrega el repositorio solo, no hay que hacer new
    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    public List<CategoriaModel> obtenerTodas() {
        return categoriaRepository.findAll();
    }

    // si no existe devuelve null y el controller responde 404
    public CategoriaModel obtenerPorId(Long id) {
        return categoriaRepository.findById(id).orElse(null);
    }

    // no se repite el nombre de una categoria
    public CategoriaModel guardar(CategoriaModel categoria) {
        boolean repetida = categoriaRepository.findAll().stream()
            .anyMatch(c -> c.getNombre().equalsIgnoreCase(categoria.getNombre().trim()));
        if (repetida) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una categoria con ese nombre");
        }
        categoria.setId(null);
        return categoriaRepository.save(categoria);
    }

    // regla de negocio: no se puede borrar una categoria que todavia tiene productos
    public void eliminar(Long id) {
        if (productoRepository.existsByCategoriaId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La categoria tiene productos asignados");
        }
        categoriaRepository.deleteById(id);
    }
}
