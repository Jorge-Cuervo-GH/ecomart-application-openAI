package com.aluracursos.ecomart.Controller;

import com.knuddels.jtokkit.Encodings;
import com.knuddels.jtokkit.api.ModelType;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/categorizador")
public class CategorizadorDeProductosController {

    private final ChatClient chatClient;

    public CategorizadorDeProductosController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultOptions(ChatOptions.builder()
                        .model("gpt-4o-mini")
                        .temperature(0.82)
                        .build())
                .build();
    }


    @GetMapping
    public String categorizarProductos(String producto){
        var system = """
                Actúa como un experto en categorización de productos.
                Escoge una categoria de las siguientes:
                1 Higiene personal
                2 Electronicos
                3 Deportivos
                otras categorias que consideres
                
                Ejemplo de uso:
                Producto: pelota de futbol
                Categoria: Deportivos
                """;
        // Contador de tokens
        var tokens = contadorDeTokens(system, producto);
        System.out.println("Tokens utilizados: " + tokens);

        //luego de contar los tokens, se puede decidir con un if el modelo a utilizar
        return this.chatClient.prompt()
                .system(system)
                .user(producto)
                .options(ChatOptions.builder()
                        .temperature(0.82)
                        .build())
                .advisors(new SimpleLoggerAdvisor())
                .call()
                .content();
    }

    private int contadorDeTokens(String system, String user){
        var registry = Encodings.newDefaultEncodingRegistry();
        var enc = registry.getEncodingForModel(ModelType.GPT_4O_MINI);
        return enc.countTokens(system + user);
    }
}



