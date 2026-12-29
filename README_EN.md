<p align="center">
  <img src="https://user-images.githubusercontent.com/71620349/185368586-aed82d30-1534-453d-86ff-ecfa9d0f35bd.png" width="256" alt="Know Streaming logo" />
</p>

<p align="center">
  <a href="README.md">中文</a> |
  <a href="README_EN.md">English</a>
</p>

<p align="center">
  <a href="https://knowstreaming.com">Official Website</a> |
  <a href="https://github.com/didi/KnowStreaming/releases">Downloads</a> |
  <a href="https://doc.knowstreaming.com/product">Documentation</a>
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

## Overview

`Know Streaming` is a cloud-native Kafka management and governance platform shaped by years of Kafka operations experience in Internet companies. It focuses on Kafka operations, monitoring and alerting, resource governance, and multi-active disaster recovery. The platform provides a visual, intelligent, and extensible experience for users and operators.

We are collecting information from Know Streaming users to help us improve the project. Please share your use case in [issue #663](https://github.com/didi/KnowStreaming/issues/663) and support the [Know Streaming users list](https://github.com/didi/KnowStreaming/issues/663).

## Key Capabilities

- 👀 **Non-invasive integration and broad coverage**
  - Manage multiple `Apache Kafka` versions from `0.10.x` through `3.x.x` without intrusive changes, including versions running in `ZK` or `Raft` mode. The compatible architecture is extensible and helps improve cluster management.

- 🌪️ **Low operational overhead and a GUI-driven experience**
  - Frequently used CLI capabilities are organized into clear product workflows and an intuitive GUI. The platform provides GUI management for Cluster, Broker, Zookeeper, Topic, ConsumerGroup, Message, ACL, Connect, and other components, helping users get started quickly.

- 👏 **Cloud-native and pluggable**
  - Built on cloud-native principles with horizontal scalability. Adding nodes increases collection and service capacity, while pluggable enterprise features cover observability integrations, resource governance, and multi-active disaster recovery.

- 🚀 **Professional capabilities**
  - **Cluster management** with one-click onboarding, health analysis, and core component observability.
  - **Improved observability** with multi-dimensional metric dashboards and observability best practices.
  - **Anomaly inspection** with multi-dimensional cluster health checks and health scoring.
  - **Enhanced operations** with cluster load balancing, Topic replica scaling, and Topic replica migration.

## Product Screenshot

<p align="center">
  <img src="https://img-ys011.didistatic.com/static/dc2img/do1_sPmS4SNLX9m1zlpmHaLJ" width="768" alt="Know Streaming product screenshot" />
</p>

## Documentation

### Development Guides

- [Build and packaging guide](docs/install_guide/源码编译打包手册.md) _(Chinese documentation)_
- [Standalone deployment guide](docs/install_guide/单机部署手册.md) _(Chinese documentation)_
- [Version upgrade guide](docs/install_guide/版本升级手册.md) _(Chinese documentation)_
- [Local source startup guide](docs/dev_guide/本地源码启动手册.md) _(Chinese documentation)_
- [No data on the page troubleshooting guide](docs/dev_guide/页面无数据排查手册.md) _(Chinese documentation)_

### Product Guides

- [Product user guide](docs/user_guide/用户使用手册.md) _(Chinese documentation)_
- [Differences between versions 2.x and 3.x](docs/user_guide/新旧对比手册.md) _(Chinese documentation)_
- [FAQ](docs/user_guide/faq.md) _(Chinese documentation)_

You can also visit the [online documentation](https://doc.knowstreaming.com/product) _(Chinese documentation)_.

## Contributing

1. Read how to [contribute source code](https://doc.knowstreaming.com/product/10-contribution) _(Chinese documentation)_.
2. Follow the [contribution process](https://doc.knowstreaming.com/product/10-contribution#102-贡献流程) _(Chinese documentation)_.
3. Learn about the [open-source incentive program](https://doc.knowstreaming.com/product/10-contribution#105-开源激励计划) _(Chinese documentation)_.
4. See the [contributor list](https://doc.knowstreaming.com/product/10-contribution#106-贡献者名单) _(Chinese documentation)_.

Contributors can also receive a Know Streaming open-source community certificate.

## Join the Community

### Knowledge Planet

<p align="left">
  <img src="https://user-images.githubusercontent.com/71620349/185357284-fdff1dad-c5e9-4ddf-9a82-0be1c970980d.JPG" height="180" alt="Kafka community QR code" />
</p>

Join the [Kafka Chinese community](https://z.didi.cn/5gSF9) on Knowledge Planet to connect with Kafka practitioners and enthusiasts, share knowledge, and follow industry updates.

When asking a question, please include the environment, version, steps to reproduce, and any error or warning messages so community members can help efficiently.

### WeChat Group

Add the PMC account `zhangliangmike` on WeChat and include “KnowStreaming” in the note when applying to join the group.

If Know Streaming helps you, please consider giving the project a Star. Thank you for supporting the open-source community.

<p align="left">
  <img src="https://user-images.githubusercontent.com/71620349/192257217-c4ebc16c-3ad9-485d-a914-5911d3a4f46b.png" width="116" alt="WeChat group QR code" />
</p>

## License

Know Streaming is licensed under the [AGPL-3.0 license](LICENSE).
