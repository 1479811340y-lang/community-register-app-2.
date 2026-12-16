# 授权码系统部署说明

## 当前进度
- Android 客户端已接入联网激活接口和启动时授权校验。
- Cloudflare Worker 服务端代码已准备好：`worker.js`。
- APK 已成功编译，但客户端中的服务器地址目前仍是占位符 `https://YOUR-WORKER.workers.dev`。
- **必须先部署 Worker，再把实际服务器地址填入客户端并重新编译 APK，才能真实使用授权码。**

## 你只需要先完成一次服务器部署

### 第 1 步：创建 Cloudflare Worker
1. 登录 Cloudflare：https://dash.cloudflare.com/
2. 打开 **Workers 和 Pages**。
3. 点击 **创建**，选择 **创建 Worker**。
4. 给 Worker 起名，例如 `license-check-service`，点击部署。
5. 进入刚创建的 Worker，选择 **编辑代码**。
6. 删除编辑器原有代码，把本目录的 `worker.js` 全部内容复制进去，点击 **部署**。

### 第 2 步：创建授权数据存储
1. 回到 **Workers 和 Pages**，打开 **KV**（有些界面在 Storage & databases 下）。
2. 创建一个 KV Namespace，名称可填 `LICENSES`。
3. 打开刚才的 Worker，进入 **Settings / Bindings**。
4. 添加 **KV Namespace**，变量名必须填写 `LICENSES`，Namespace 选择刚创建的那个，保存并重新部署。

### 第 3 步：设置管理员密钥
1. 在 Worker 的 **Settings / Variables and Secrets** 中添加 Secret。
2. 名称填写 `ADMIN_KEY`，值设置为一段自己保存好的长随机密码。
3. 保存并部署。**不要把这个管理员密钥发给别人，也不要写进 APK。**

### 第 4 步：把 Worker 地址发回来
Worker 页面会显示类似下面的地址：

`https://license-check-service.你的账户.workers.dev`

把你实际看到的完整 `workers.dev` 地址发给开发者。之后需要把地址写入 Android 客户端的 `API_BASE` 并重新编译 APK。

## 授权接口（部署完成后使用）

### 创建授权码
POST `/api/admin/create`
请求头：`x-admin-key: 你的 ADMIN_KEY`
请求体示例：`{"count":5,"days":30}`
表示生成 5 个、有效期 30 天的授权码。

### 停用授权码
POST `/api/admin/revoke`
请求头：`x-admin-key: 你的 ADMIN_KEY`
请求体示例：`{"code":"LK-XXXXXX-YYYYYY"}`

### 客户端激活
POST `/api/activate`
请求体：`{"code":"授权码","deviceId":"设备标识"}`
首次成功激活会绑定设备。

### 客户端校验
POST `/api/validate`
请求体：`{"token":"登录令牌","deviceId":"设备标识"}`

## 重要安全说明
- 这是基础授权系统原型。正式公开使用前，建议增加管理员操作界面、请求频率限制、审计日志，并限制管理接口来源。
- 不要把 `ADMIN_KEY` 写入 APK 或提交到公开仓库。
- 授权码一旦首次激活会绑定设备；停用或到期后会拒绝验证。
