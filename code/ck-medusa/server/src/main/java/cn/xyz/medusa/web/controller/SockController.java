package cn.xyz.medusa.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import cn.xyz.medusa.socket.WebSocketServer;

/**
 * TODO: 测试 websocket
 * @author Zhang Peng
 * @date 18:55.
 */
@Controller
@RequestMapping("/sock")
public class SockController {

    @RequestMapping(value = "/sendAll")
    public void sendAll(@RequestParam("text") String text) {
        WebSocketServer.sendAll(text);
    }

    @RequestMapping(value = "/send")
    public void send(@RequestParam("id") String id, @RequestParam("text") String text) {
        WebSocketServer.send(id, text);
    }
}
