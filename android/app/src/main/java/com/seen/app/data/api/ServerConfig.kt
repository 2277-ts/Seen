package com.seen.app.data.api

/**
 * 服务器配置
 *
 * 开发环境：
 *   模拟器 → http://10.0.2.2:8001/
 *   真机   → http://<电脑局域网IP>:8001/
 *
 * 生产环境：
 *   有域名 → https://your-domain.com/
 *   无域名 → http://<服务器公网IP>:8001/
 *
 * 部署后修改 [BASE_URL] 为实际地址，重新构建 APK
 */
object ServerConfig {
    // ⚠️ 部署到生产环境时修改这里！
    var BASE_URL: String = "https://seen.twocreate.cn/"
        private set

    fun setProduction(url: String) {
        BASE_URL = url.trimEnd('/') + "/"
    }
}
