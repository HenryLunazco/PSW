package com.techtrend.pagos.client;

import com.techtrend.pagos.dto.CartSummaryResponse;
import com.techtrend.pagos.exception.CartEmptyException;
import com.techtrend.pagos.exception.CartNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Component
public class CartClient {

    private final RestTemplate restTemplate;
    private final String carritoUrl;

    public CartClient(RestTemplate restTemplate,
                      @Value("${services.carrito.url}") String carritoUrl) {
        this.restTemplate = restTemplate;
        this.carritoUrl = carritoUrl;
    }

    /**
     * Llama a GET /api/carrito/{usuarioId}/resumen-pago con el token de Auth.
     * Lanza CartNotFoundException (404) o CartEmptyException (422) según contrato.
     */
    public CartSummaryResponse getCartSummary(UUID usuarioId, String token) {
        // Nuevo endpoint: ahora el carrito identifica al usuario por el token JWT
        String url = carritoUrl + "/api/carrito/resumen-pago";

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        // Enviamos el ID en un header especial para que el FAKE pueda simular errores (404/422)
        headers.set("X-User-Context", usuarioId.toString());
        
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<CartSummaryResponse> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, CartSummaryResponse.class);
            return response.getBody();

        } catch (HttpClientErrorException.NotFound e) {
            throw new CartNotFoundException("Carrito no encontrado para el usuario: " + usuarioId);
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.UNPROCESSABLE_ENTITY) {
                throw new CartEmptyException("El carrito está vacío");
            }
            throw ex;
        }
    }
}
