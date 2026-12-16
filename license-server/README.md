# 授权码系统（独立项目）

## 已提交内容
- `license-app/`：Android 原生 Java 演示客户端。
- `license-server/worker.js`：Cloudflare Worker 服务端接口，使用 KV 保存授权记录。

## 服务端部署（免费额度可用于小规模测试）
1. 在 Cloudflare 创建 Worker，把 `license-server/worker.js` 内容粘贴部署。
2. 创建 KV Namespace，绑定变量名 `LICENSES`。
3. 在 Worker Settings > Variables and Secrets 添加 Secret：`ADMIN_KEY`（使用足够长的随机值）。
4. 部署后用下列 API 管理卡密。

## API
### 创建卡密
POST `/api/admin/create`
Header: `x-admin-key: 管理员密钥`
JSON: `{"count":5,"days":30}`
返回生成的卡密列表。

### 停用卡密
POST `/api/admin/revoke`
Header: `x-admin-key: 管理员密钥`
JSON: `{"code":"LK-XXXXXX-YYYYYY"}`

### 客户端激活
POST `/api/activate`
JSON: `{"code":"LK-XXXXXX-YYYYYY","deviceId":"设备唯一标识"}`
首次激活绑定设备；过期、停用或换设备会拒绝。成功返回 24 小时会话 token。

## 重要说明
当前 APK 仍是离线演示客户端，测试码仅用于演示；它尚未接入上面的 Worker。服务端文件已提交，但必须完成 Cloudflare 部署并把 Worker 地址接入 Android 客户端，才能称为真正联网授权。不要把管理员密钥写进 APK。
