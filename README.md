# AI 法律咨询与律师服务系统

基于 Spring Boot、Vue 3 和 LangChain4j 的法律咨询原型，结合通义千问、Pinecone 知识检索和人工律师聊天。

## 功能

- AI 流式咨询与按律师隔离的 RAG 知识库。
- 律师资料、申请、执业经历、案例及咨询相关页面。
- 用户与律师的 WebSocket 实时聊天。
- 语音识别、语音合成及图片分析相关接口。

## 项目结构

```text
sys-boot/
  lawSystem/        # 主后端，默认 8080
  Lawyer-RAG/       # 独立知识库服务，默认也占用 8080
  demo/             # Pinecone 实验代码
  langchain4j-demo/ # LangChain4j 实验代码
sys-vue3/
  law-system/       # Vue 3 前端，默认 8081
```

四个 Java 模块为独立 Maven 项目，没有聚合 pom。`lawSystem` 和 `Lawyer-RAG` 默认不可同时占用 8080，需按实际运行方式修改端口。本公开仓库合并存放源码，未包含本地项目的嵌套 Git 历史。

## 环境与配置

需要 Java 17 或兼容 JDK、Maven、MySQL、Node.js（^20.19.0 或 >=22.12.0）和 pnpm。后端配置位于各模块 `src/main/resources/application.yaml`。

为启动后端的终端或 IDE 注入以下环境变量：

| 变量 | 用途 |
| --- | --- |
| `DB_USERNAME` | MySQL 用户，默认 root |
| `DB_PASSWORD` | MySQL 密码 |
| `DASHSCOPE_API_KEY` | 通义千问密钥 |
| `PINECONE_API_KEY` | Pinecone 密钥 |
| `PINECONE_HOST` | 自有 Pinecone 索引的完整 endpoint |
| `JWT_SECRET` | JWT 签名密钥：本库使用的 JJWT 接口将字符串视为 Base64，需提供至少 32 个随机字节编码后的 Base64 字符串 |
| `OSS_ACCESS_KEY_ID` | 阿里云 OSS 凭据 ID |
| `OSS_ACCESS_KEY_SECRET` | 阿里云 OSS 凭据 secret |
| `OSS_BUCKET_NAME` | 自有 OSS 存储桶名称 |

系统不会自动加载根目录 `.env`。数据库默认名为 `law_system`，请按实际环境调整连接地址。Pinecone 索引名称、区域以及 OSS endpoint、区域须与自己的云资源一致。实验模块的数据库名称以各自配置为准。

**当前源码未附带完整数据库建表脚本或数据库导出文件。** 仅克隆仓库无法完成数据库初始化，需要自行准备与实体及 Mapper 对应的数据库结构。此公开版本提供源码参考，不承诺开箱即用。

## 启动

在主后端目录运行：

```bash
cd sys-boot/lawSystem
mvn spring-boot:run
```

在另一个终端启动前端：

```bash
cd sys-vue3/law-system
pnpm install --frozen-lockfile
pnpm dev
```

前端开发地址为 `http://localhost:8081`。HTTP `/api` 代理到后端 8080；部分 WebSocket 使用 `ws://localhost:8080`，部署到其他主机时需要相应调整。实验模块中的文件加载示例使用相对于模块工作目录的路径，应从对应 Maven 模块目录运行。

## 公开版本说明与验证

- 本公开副本移除了固定 API 密钥、数据库密码和 JWT 签名值，改为环境变量读取。
- 不包含个人照片、私人文档、真实律师知识库资料、旧提交历史、依赖目录、编译产物和本地 IDE 配置。知识库样例及默认头像已替换为通用演示内容。
- 原本地项目和三个独立 Git 仓库保留不变。
- 公开副本的 `pnpm build` 已通过；构建提示部分 JavaScript 包体积较大。
- 当前环境无 Maven，未验证后端编译、数据库连接或云服务调用。

此仓库是学习与原型项目。现有登录逻辑包含明文密码匹配，部署前需完善身份认证、权限与密码存储。AI 输出为辅助信息，需要专业人士核实。

GitHub 公开仓库提供源码浏览和下载，不代表已部署在线咨询网站。
