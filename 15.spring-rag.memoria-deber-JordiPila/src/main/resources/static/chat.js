function getConversationId() {
    let id = sessionStorage.getItem("conversationId");
    if (!id) {
        id = crypto.randomUUID();
        sessionStorage.setItem("conversationId", id);
    }
    return id;
}

async function sendMessage(message, onToken, onDone) {
    const response = await fetch("/api/chat", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            message,
            conversationId: getConversationId(),
        }),
    });

    const reader = response.body.getReader();
    const decoder = new TextDecoder();
    let buffer = "";

    while (true) {
        const { value, done } = await reader.read();
        if (done) break;

        buffer += decoder.decode(value, { stream: true });
        const lines = buffer.split("\n\n");
        buffer = lines.pop();

        for (const chunk of lines) {
            const eventLine = chunk.split("\n").find(l => l.startsWith("event:"));
            const dataLine = chunk.split("\n").find(l => l.startsWith("data:"));
            if (!eventLine || !dataLine) continue;

            const event = eventLine.replace("event:", "").trim();
            const data = dataLine.replace("data:", "").trim();

            if (event === "token") {
                onToken(atob(data));
            } else if (event === "done") {
                onDone();
            }
        }
    }

    function enviar() {
        const input = document.getElementById("input");
        const mensajes = document.getElementById("mensajes");
        const texto = input.value;
        input.value = "";

        const div = document.createElement("div");
        mensajes.appendChild(div);

        sendMessage(texto,
            (chunk) => { div.textContent += chunk; },
            () => {}
        );
    }
}