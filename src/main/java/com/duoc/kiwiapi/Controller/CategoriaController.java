package com.duoc.kiwiapi.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import jakarta.validation.Valid;

//Importes sin base creada. (Nombres de files puestos por el momento.)
import com.duoc.kiwiapi.Model.CategoriaModel;
//la funcion usada desde Service es un nombre teorico tambien.
import com.duoc.kiwiapi.Service.CategoriaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController 
@RequestMapping("/api/v1/categorias")
@CrossOrigin(origins = "http://localhost:3000") //Cross para React.
//Define los detalles del apartado del controlador en la api.
@Tag(name = "Categorías", description = "Gestión de categorías [Fragil / No Fragil]")
public class CategoriaController {
    @Autowired 
    private CategoriaService categoriaService;

    @GetMapping 
    //Define la accion de la operacion a realizar.
    @Operation(
        summary = "Listar todas las categorías", 
        description = "Obtiene la lista de las categorías disponibles."
    )
    //Se definen los tipos de respuesta que entrega la api.
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista obtenida con éxito"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<List<CategoriaModel>> listarCategorias() {
        System.out.println("[CategoriaController] -> listarCategorias");
        List<CategoriaModel> categorias = categoriaService.obtenerTodas();
        return ResponseEntity.ok(categorias); //200 OK.
    }

    @PostMapping
    @Operation(summary = "Crear una categoría", description = "Agrega una categoría nueva. El nombre no se puede repetir.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Categoría creada"),
        @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre")
    })
    public ResponseEntity<CategoriaModel> crearCategoria(@Valid @RequestBody CategoriaModel categoria) {
        System.out.println("[CategoriaController] -> crearCategoria");
        CategoriaModel nueva = categoriaService.guardar(categoria);
        return ResponseEntity.status(HttpStatus.CREATED).body(nueva); //201 Created.
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una categoría", description = "Elimina una categoría si no tiene productos asignados.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Categoría eliminada"),
        @ApiResponse(responseCode = "404", description = "La categoría no existe"),
        @ApiResponse(responseCode = "409", description = "La categoría tiene productos asignados")
    })
    public ResponseEntity<Void> eliminarCategoria(@PathVariable Long id) {
        System.out.println("[CategoriaController] -> eliminarCategoria id=" + id);
        if (categoriaService.obtenerPorId(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); //404 Not found.
        }
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build(); //204 No content.
    }
}
