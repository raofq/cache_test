# 代码检索规则

**你必须优先使用 jCodeMunch MCP 工具进行所有代码检索，而不是直接读取文件。**

## 工作流程

1. 需要查找代码时，首先调用 jCodeMunch 的 MCP 工具
2. 使用 `list_repos` 查看已索引的仓库
3. 使用 `search_symbols` 按函数名/类名搜索
4. 使用 `get_symbol` 获取具体的代码实现
5. 仅在以下情况才回退到直接读取文件：
    - jCodeMunch 未索引该仓库
    - 需要查看不在符号索引中的内容（如配置文件）
    - MCP 服务器连接失败

## 示例

- 要查找 `authenticate` 函数 → 用 `search_symbols`
- 要获取某个类的完整代码 → 用 `get_symbol`
- 要了解文件结构 → 用 `get_file_outline`

**重要：不要为了找一个函数而去读取整个文件。**