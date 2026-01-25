    package com.example.demo.handalers;

    import org.springframework.web.socket.CloseStatus;
    import org.springframework.web.socket.TextMessage;
    import org.springframework.web.socket.WebSocketSession;
    import org.springframework.web.socket.handler.TextWebSocketHandler;
    import tools.jackson.databind.JsonNode;
    import tools.jackson.databind.ObjectMapper;

    import java.util.Map;
    import java.util.Set;
    import java.util.concurrent.ConcurrentHashMap;

    public class BoardCastHandaler extends TextWebSocketHandler {

        private static final Map<String, WebSocketSession> usersList = new ConcurrentHashMap<>();
        private static final ObjectMapper objectMapper = new ObjectMapper();


    //    @Override
    //    public void afterConnectionEstablished(WebSocketSession session)throws  Exception{
    //            usersList.put(session.getId(), session);
    //        System.out.println("New Connection Established"+session);
    //        session.sendMessage(new TextMessage("Server Welcome you are not connected."));
    //    }

        @Override
        public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
            JsonNode json = objectMapper.readTree(message.getPayload());
            String type = json.get("action").asText();

            if (type.equals("IDENTITY")) {
                String name = json.get("name").asText();
                usersList.put(name, session);

                // Use "userName" here
                session.getAttributes().put("userName", name);
                session.sendMessage(new TextMessage("Server: You are registered as " + name));

            } else if (type.equals("CREATE")) {
                String roomID = json.get("roomID").asText();


                // Use "userName" here to match
                String senderName = (String) session.getAttributes().get("userName");

                // Safety Check: Did the sender identify themselves first?
                if (senderName == null) {
                    session.sendMessage(new TextMessage("Error: You must IDENTITY yourself first!"));
                    return;
                }

                WebSocketSession targetSession = usersList.get(targetName);

                if (targetSession != null && targetSession.isOpen()) {
                    targetSession.sendMessage(new TextMessage("Message from " + senderName + ": " +roomID ));
                } else {
                    session.sendMessage(new TextMessage("Server Error: User " + targetName + " is offline."));
                }
            }
            else if(type.equals("PUBLIC")){
                String senderName = (String) session.getAttributes().get("userName");
                for(Map.Entry<String, WebSocketSession> entry : usersList.entrySet()){
                    if(entry.getValue().isOpen()){
                        entry.getValue().sendMessage(new TextMessage("Message from " + senderName + ": " + json.get("data").asText()));

                    }
                }
            }
        }

        @Override
        public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) {
            String name = (String) session.getAttributes().get("userName");
            if (name != null) {
                usersList.remove(name);
                System.out.println(name + " has disconnected.");
            }
        }
    }
