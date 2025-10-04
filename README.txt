Wiheto JavaFX 浏览器
运行前提：
1. 安装 JDK 21（或兼容版本）。
2. 使用 Gradle 构建（项目已包含 build.gradle，需本机安装 Gradle 或在 IDE 中直接运行）。\r\n\r\n在 IDE 中运行：\r\n- 打开项目，运行 Application 主类：com.wiheto.browser.MainApp\r\n\r\n命令行运行（如已安装 Gradle）：\r\n- 在 PowerShell 中执行：\r\n  cd c:\\Users\\Administrator\\Desktop\\WihetoTeams
  gradle run\r\n\r\n功能：\r\n- 地址栏输入网址（仅支持 http/https），按 Enter 或点击“打开”。\r\n- 返回、前进、刷新、主页。\r\n- 默认主页：Bing。\r\n\r\n安全与限制：\r\n- 拦截非 http/https（如 javascript:、file:）。\r\n- 不创建任何 HTML 文件，UI 全部由 JavaFX 构建。\r\n