# IntelliJ IDEA 项目配置指南

## 快速配置步骤

### 1. 首次打开项目
```
步骤1: 启动IDEA
步骤2: 选择 "Open" → 选择 "mimo-cli" 文件夹
步骤3: 等待IDEA自动导入Maven项目
步骤4: 点击右下角弹出的 "Load Maven Project"
```

### 2. 配置项目SDK
```
File → Project Structure → Project SDK
- 选择: Java 11 或更高版本
- 如果没有: 点击 "Add SDK" → "Download JDK"
```

### 3. 下载依赖
```
方法1: 自动下载
- IDEA会自动开始下载，等待完成即可

方法2: 手动触发
- 右侧Maven窗口 → 点击刷新按钮 🔄
- 或运行: mvn dependency:resolve
```

### 4. 验证配置
```
检查项:
✅ 外部库中有4个依赖包
✅ 没有红色错误提示
✅ Main.java可以正常运行
```

## 详细配置说明

### Maven配置检查
```
File → Settings → Build, Execution, Deployment → Build Tools → Maven
- Maven home path: Bundled (Maven 3)
- User settings file: (默认)
- Local repository: (默认)
```

### 运行配置
```
创建运行配置:
1. 右键 Main.java → "Run 'Main.main()'"
2. 点击运行配置名称旁边的下拉箭头
3. 选择 "Edit Configurations"
4. 在 "Program arguments" 中输入: --help
5. 点击 "Apply" → "OK"
```

### 代码检查
```
确保以下导入没有红色波浪线:
- import org.apache.commons.cli.*;
- import org.slf4j.Logger;
- import org.apache.http.client.methods.HttpPost;
- import com.fasterxml.jackson.databind.ObjectMapper;
```

## 故障排除

### 问题1: "Package does not exist" 错误
```
解决方案:
1. 检查网络连接
2. 重新下载依赖: mvn clean compile
3. 检查pom.xml语法是否正确
```

### 问题2: Maven下载慢
```
解决方案: 配置阿里云镜像
1. 创建: C:\Users\你的用户名\.m2\settings.xml
2. 添加阿里云镜像配置
3. 重启IDEA
```

### 问题3: JDK版本不匹配
```
解决方案:
1. 下载JDK 11: https://adoptium.net/
2. 在IDEA中配置: File → Project Structure → SDKs
3. 添加新JDK → 选择安装目录
```

## 常用命令

### 在IDEA终端中执行:
```bash
# 编译项目
mvn compile

# 运行测试
mvn test

# 打包JAR
mvn clean package

# 清理并重新构建
mvn clean install

# 跳过测试打包
mvn clean package -DskipTests
```

### 运行演示:
```bash
# 运行演示脚本
.\demo.bat

# 运行简单测试
.\simple-test.bat
```

## 项目结构验证

成功配置后，你应该看到:
```
✅ External Libraries 中包含:
   - commons-cli-1.5.0.jar
   - httpclient-4.5.13.jar
   - jackson-databind-2.15.2.jar
   - slf4j-simple-2.0.9.jar

✅ 源代码没有编译错误
✅ Main.java可以正常运行
✅ 可以执行Maven命令
```

## 联系支持

如果遇到问题:
1. 检查IDEA版本是否支持Maven
2. 确认网络可以访问Maven中央仓库
3. 查看IDEA的 "Event Log" 获取详细错误信息

或者复制错误信息，我可以帮你分析解决。