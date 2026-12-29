<p align="center">
  <img src="https://user-images.githubusercontent.com/71620349/185368586-aed82d30-1534-453d-86ff-ecfa9d0f35bd.png" width="256" alt="Know Streaming logo" />
</p>

<p align="center">
  <a href="README.md">中文</a> |
  <a href="README_EN.md">English</a>
</p>

<p align="center">
  <a href="https://knowstreaming.com">产品官网</a> |
  <a href="https://github.com/didi/KnowStreaming/releases">下载地址</a> |
  <a href="https://doc.knowstreaming.com/product">文档资源</a>
</p>

<p align="center">
  <a href="https://img.shields.io/github/last-commit/didi/KnowStreaming">
    <img src="https://img.shields.io/github/last-commit/didi/KnowStreaming" alt="Last commit" />
  </a>
  <a href="https://github.com/didi/KnowStreaming/releases">
    <img src="https://img.shields.io/github/v/release/didi/KnowStreaming" alt="Latest release" />
  </a>
  <a href="https://github.com/didi/KnowStreaming/blob/master/LICENSE">
    <img src="https://img.shields.io/github/license/didi/KnowStreaming" alt="License" />
  </a>
  <a href="https://github.com/didi/KnowStreaming/issues">
    <img src="https://img.shields.io/github/issues-raw/didi/KnowStreaming" alt="Open issues" />
  </a>
  <a href="https://z.didi.cn/5gSF9">
    <img src="https://img.shields.io/badge/join-%E7%9F%A5%E8%AF%86%E6%98%9F%E7%90%83-red" alt="Join the Kafka community" />
  </a>
</p>

> 云原生 Kafka 管理与治理平台｜Cloud-native Kafka management and governance platform

## Know Streaming 简介

`Know Streaming` 是一套云原生 Kafka 管控平台，脱胎于互联网企业多年的 Kafka 运营实践，专注于 Kafka 运维管控、监控告警、资源治理、多活容灾等核心场景。平台围绕用户体验、监控和运维管控进行平台化、可视化、智能化建设，为用户和运维人员提供便捷的日常操作体验。

我们正在收集 Know Streaming 用户信息，以帮助我们持续改进项目。请在 [issue #663](https://github.com/didi/KnowStreaming/issues/663) 上提供您的使用信息，支持 [谁在使用 Know Streaming](https://github.com/didi/KnowStreaming/issues/663)。

## 核心能力

- 👀 **零侵入、全覆盖**
  - 无需侵入改造 `Apache Kafka`，一键便能纳管 `0.10.x` 至 `3.x.x` 的多个 Kafka 版本，包括 `ZK` 或 `Raft` 运行模式的版本。兼容架构具备良好的扩展性，帮助您提升集群管理水平。

- 🌪️ **低门槛、界面化**
  - 提炼高频 CLI 能力，设计清晰的产品路径，提供直观的 GUI 界面，支持 Cluster、Broker、Zookeeper、Topic、ConsumerGroup、Message、ACL、Connect 等组件的 GUI 管理，帮助用户快速上手。

- 👏 **云原生、插件化**
  - 基于云原生构建，具备水平扩展能力。增加节点即可获得更强的采集及对外服务能力，并提供可热插拔的企业级特性，覆盖可观测性生态整合、资源治理、多活容灾等核心场景。

- 🚀 **专业能力**
  - **集群管理** 支持一键纳管、健康分析和核心组件观测。
  - **观测提升** 提供多维度指标观测大盘和观测指标最佳实践。
  - **异常巡检** 支持集群多维度健康巡检和健康评分。
  - **能力增强** 支持集群负载均衡、Topic 扩缩副本和 Topic 副本迁移。

## 产品图

<p align="center">
  <img src="https://img-ys011.didistatic.com/static/dc2img/do1_sPmS4SNLX9m1zlpmHaLJ" width="768" alt="Know Streaming product screenshot" />
</p>

## 文档资源

### 开发相关手册

- [打包编译手册](docs/install_guide/源码编译打包手册.md)
- [单机部署手册](docs/install_guide/单机部署手册.md)
- [版本升级手册](docs/install_guide/版本升级手册.md)
- [本地源码启动手册](docs/dev_guide/本地源码启动手册.md)
- [页面无数据排查手册](docs/dev_guide/页面无数据排查手册.md)

### 产品相关手册

- [产品使用指南](docs/user_guide/用户使用手册.md)
- [2.x 与 3.x 新旧对比手册](docs/user_guide/新旧对比手册.md)
- [FAQ](docs/user_guide/faq.md)

也可以访问[在线文档](https://doc.knowstreaming.com/product)。

## 成为社区贡献者

1. [贡献源码](https://doc.knowstreaming.com/product/10-contribution)，了解如何成为 Know Streaming 的贡献者。
2. [具体贡献流程](https://doc.knowstreaming.com/product/10-contribution#102-贡献流程)。
3. [开源激励计划](https://doc.knowstreaming.com/product/10-contribution#105-开源激励计划)。
4. [贡献者名单](https://doc.knowstreaming.com/product/10-contribution#106-贡献者名单)。

参与贡献还可以获取 Know Streaming 开源社区证书。

## 加入技术社区

### 知识星球

<p align="left">
  <img src="https://user-images.githubusercontent.com/71620349/185357284-fdff1dad-c5e9-4ddf-9a82-0be1c970980d.JPG" height="180" alt="Kafka community QR code" />
</p>

我们正在组建国内的 Kafka 中文社区。欢迎在[知识星球](https://z.didi.cn/5gSF9)结交 Kafka 从业者和爱好者，分享知识并了解行业资讯。

提问时请尽量一次性描述清楚环境信息，包括使用版本、操作步骤以及报错或警告信息，方便社区成员快速协助。

### 微信群

添加 PMC `zhangliangmike` 的微信号，并备注“KnowStreaming”申请入群。

加入前欢迎为 Know Streaming 点一下 Star，感谢你对开源社区的支持。

<p align="left">
  <img src="https://user-images.githubusercontent.com/71620349/192257217-c4ebc16c-3ad9-485d-a914-5911d3a4f46b.png" width="116" alt="WeChat group QR code" />
</p>

## License

Know Streaming 基于 [AGPL-3.0 许可证](LICENSE) 发布。
