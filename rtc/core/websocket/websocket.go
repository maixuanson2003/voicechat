package websocket

import (
	"log"
	"net/http"

	"github.com/gorilla/mux"
	"github.com/gorilla/websocket"
)

var Upgrader = websocket.Upgrader{
	ReadBufferSize:  1024,
	WriteBufferSize: 1024,
}
var storeConnect = make(map[string][]*websocket.Conn)

func HandleWebsocket(resposne http.ResponseWriter, request *http.Request) {
	connectWebsocket, err := Upgrader.Upgrade(resposne, request, nil)
	route := mux.Vars(request)
	roomId := route["id"]
	if err != nil {
		log.Print(err)
		return
	}
	storeConnect[roomId] = append(storeConnect[roomId], connectWebsocket)
	defer connectWebsocket.Close()
	for {
		_, message, err := connectWebsocket.ReadMessage()
		if err != nil {
			log.Println(err)
			break
		}

		log.Printf("Received message: %s", message)
	}
}
