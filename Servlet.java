import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import com.azure.ai.openai.OpenAIClient;
import com.azure.ai.openai.OpenAIClientBuilder;
import com.azure.ai.openai.models.ChatCompletionsOptions;
import com.azure.ai.openai.models.ChatMessage;
import com.azure.ai.openai.models.ChatRole;
import com.azure.core.credential.AzureKeyCredential;
import java.util.Arrays;

@WebServlet("/chat")
public class Servlet extends HttpServlet {
    private static final String API_KEY = "YOUR_API_KEY";
    private static final String API_BASE = "YOUR_API_BASE";
    private static final String DEPLOYMENT_NAME = "YOUR_DEPLOYMENT_NAME";

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Get user input
        String userMessage = req.getParameter("input_box");
        if (userMessage == null || userMessage.trim().isEmpty()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Input message is missing");
            return;
        }

        // Create OpenAI client
        OpenAIClient client = new OpenAIClientBuilder()
                .credential(new AzureKeyCredential(API_KEY))
                .endpoint(API_BASE)
                .buildClient();

        // Create chat messages
        ChatMessage systemMessage = new ChatMessage(ChatRole.SYSTEM).setContent("You are a helpful assistant.");
        ChatMessage userInputMessage = new ChatMessage(ChatRole.USER).setContent(userMessage);

        // Prepare chat completion options
        ChatCompletionsOptions options = new ChatCompletionsOptions(Arrays.asList(systemMessage, userInputMessage));

        // Get response from Azure OpenAI
        String responseMessage;
        try {
            var response = client.getChatCompletions(DEPLOYMENT_NAME, options);
            if (!response.getChoices().isEmpty()) {
                responseMessage = response.getChoices().get(0).getMessage().getContent();
            } else {
                responseMessage = "Sorry, I couldn't process your request.";
            }
        } catch (Exception e) {
            e.printStackTrace();
            responseMessage = "Error: Unable to process your request. Please check the server logs for details.";
        }

        // Inject the response back into the same HTML
        resp.setContentType("text/html");
        try (PrintWriter out = resp.getWriter()) {
            resp.setContentType("text/plain");
            resp.getWriter().write(responseMessage);
        }
    }
}
