package utez.auxiliar;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/multas")
public class MultaController {

    private static final Map<String, Double> TARIFAS = Map.of(
        "infantil", 3.0,
        "general", 5.0,
        "referencia", 10.0,
        "academico", 8.0
    );

    @GetMapping
    public Map<String, Object> calcularMulta(
            @RequestParam String seccion,
            @RequestParam(defaultValue = "1") int diasAtraso) {

        String clave = seccion.trim().toLowerCase();
        double multaPorDia = TARIFAS.getOrDefault(clave, 5.0);
        int diasValidos = Math.max(diasAtraso, 0);
        double multaTotal = multaPorDia * diasValidos;

        return Map.of(
            "seccion", seccion,
            "diasAtraso", diasValidos,
            "multaPorDia", multaPorDia,
            "multaTotal", multaTotal
        );
    }
}
