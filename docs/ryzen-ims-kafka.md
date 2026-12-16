### 接入方让scheduler启动账号

```shell
echo '{"code":"cmd-001","type":"STARTUP","imType":"MEI_TUAN","accountCode":"123"}' |
bin/kafka-console-producer.sh --bootstrap-server 192.168.188.3:9092  --topic ims.scheduler.command
```

### 接入方让scheduler停止账号

```shell
echo '{"code":"cmd-001","type":"SHUTDOWN","imType":"MEI_TUAN","accountCode":"123"}' |
bin/kafka-console-producer.sh --bootstrap-server 192.168.188.3:9092  --topic ims.scheduler.command
```

### 接入方让scheduler发送消息

```shell
echo '{"commandCode":"10001","imType":"MEI_TUAN","accountCode":"123","conversationCode":"2120435031268417563","content":"你好呀"}' |
bin/kafka-console-producer.sh --bootstrap-server 192.168.188.3:9092  --topic ims.scheduler.send
```

<hr />

### scheduler分配executor

```shell
echo '{"id":"cmd-001","executorCode":"001","type":"ASSIGN","assignment":{"id":"assignment-001","imType":"MEI_TUAN","accountCode":"123"}}' |
bin/kafka-console-producer.sh --bootstrap-server 192.168.188.3:9092  --topic ims-executor-command
```

### scheduler释放executor

```shell
echo '{"id":"cmd-002","executorCode":"001","type":"RELEASE"}' |
bin/kafka-console-producer.sh --bootstrap-server 192.168.188.3:9092  --topic ims-executor-command
```

### scheduler让executor发送消息

```shell
echo '{"taskId":10004,"imType":"MEI_TUAN", "executorCode":"001","accountCode":"123","conversationCode":"2120435031268417563","content":"你好呀"}' |
bin/kafka-console-producer.sh --bootstrap-server 192.168.188.3:9092  --topic ims-executor-task.request
```

<hr />

# kafka

## kafka-public

### topic

topic的设计要考虑ACL的通配

| topic                     | 方向                  | partitions | routeKey     | executer | scheduler |
|---------------------------|-----------------------|------------|--------------|----------|-----------|
| ims.scheduler-to-executor | scheduler -> executer | 1          | executorCode | R        | W         |
| ims.executor-to-scheduler | executer -> scheduler | 3          | executorCode | W        | R         |

### ACL

- 执行器账号: ims_executor

## kafka-default (private)

### topic

| topic                | 描述                | partitions | routeKey    | scheduler | 接入方 |
|----------------------|---------------------|------------|-------------|-----------|--------|
| ims.app-to-scheduler | 接入方 -> scheduler | 3          | accountCode | R         | W      |
| ims.scheduler-to-app | scheduler -> 接入方 | 3          | accountCode | W         | R      |

