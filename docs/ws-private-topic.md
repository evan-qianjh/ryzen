# 消息

## 订阅报文

```json5
{
  "id": "123",
  "action": "subscribe",
  "params": [
    "private#ims_message"
  ]
}
```

## 推送报文

### INSERT

```json5
{
  "id": "4240762004625214",
  "topic": "private#ims_message",
  "type": "INSERT",
  // INSERT/DELETE/READ
  "data": {
    "id": "2125096152148336642",
    "seq": "5123662",
    "direction": "OUTBOUND",
    // 方向：INBOUND(客户发来)/OUTBOUND(发给客户)
    "senderName": "kaboqiangongceshi",
    // 发送人名称
    "senderAvatar": "https://p1.meituan.net/dpmerchantpic/76a334f5d106283a6c5189d7365bd0c8769430.jpg%40300w_225h_1e_1l%7Cwatermark%3D1%26%26r%3D1%26p%3D9%26x%3D2%26y%3D2%26relative%3D1%26o%3D20%7Climit_100k",
    "content": "谢谢呢",
    // TEXT/IMAGE/VIDEO/FILE/CARD
    "contentType": "TEXT",
    "sentTime": 1795615424778,
    "readTime": 1795615424778,
    "version": 1,
    "preview": true,
    "conversation": {
      // 对话信息
      "id": "2123667600459792386",
      "imType": "MEI_TUAN",
      "title": "沐月若",
      "subTitle": "卡柏干洗 柯桥洗衣洗鞋中心",
      "avatar": "https://img.meituan.net/avatar/615cd98253908870ad60d03d66698ed43979.jpg",
      "matchTags": [
        "卡铂"
      ]
    }
  }
}
```

### DELETE

```json5
{
  "id": "4240762004625214",
  "topic": "private#ims_message",
  "type": "DELETE",
  "data": {
    "id": "2125096152148336642",
    "seq": "5123662",
    "conversationId": "2123667600459792386"
  }
}
```

### READ

```json5
{
  "id": "4240762004625214",
  "topic": "private#ims_message",
  "type": "READ",
  "data": {
    "id": "2125096152148336642",
    "seq": "5123662",
    "readTime": 1795615424778,
    "conversationId": "2123667600459792386"
  }
}
```

---

# 对话

## 订阅报文

```json5
{
  "id": "123",
  "action":"subscribe",
  "params": [
    "private#ims_conversation"
  ]
}
```

## 推送报文

### INSERT

```json5
{
  "id": "4240762004625214",
  "topic": "private#ims_conversation",
  "type": "INSERT",
  "data": {
    "id": "2125096152148336642",
    "imType": "MEI_TUAN",
    "title": "沐月若",
    "subTitle": "卡柏干洗 柯桥洗衣洗鞋中心",
    "avatar": "https://img.meituan.net/avatar/615cd98253908870ad60d03d66698ed43979.jpg@36w_36h_1e_1c",
    "lastMessageContent": "被子能干洗吗",
    "lastMessageContentType": "TEXT",
    "lastMessageId": "2132315240041807873",
    "lastMessageTime": 1795615424778,
    "matchTags": ["售前"]
  }
}
```

### DELETE
``` json5
{
  "id": "4240762004625214",
  "topic": "private#ims_conversation",
  "type": "DELETE",
  "data": {
    "id": "2125096152148336642"
  }
}
```