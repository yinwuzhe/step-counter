# 🚀 快速上传到GitHub

## 当前状态

✅ 本地Git仓库已初始化  
✅ 代码已提交到本地仓库  
✅ 准备推送到GitHub  

## 📋 快速步骤

### 方法一：使用推送脚本（推荐）

1. **给脚本添加执行权限**
   ```bash
   chmod +x push_to_github.sh
   ```

2. **运行脚本**（替换YOUR_USERNAME为你的GitHub用户名）
   ```bash
   ./push_to_github.sh YOUR_USERNAME
   ```

3. **按照脚本提示操作**
   - 访问 https://github.com/new 创建仓库
   - 仓库名称填写：`step-counter`
   - 不要勾选 "Initialize with README"
   - 创建完成后按回车继续

### 方法二：手动推送

1. **在GitHub创建仓库**
   - 访问 https://github.com/new
   - Repository name: `step-counter`
   - Description: `一款基于Android原生传感器的步数监测应用`
   - 选择 Public 或 Private
   - 不要勾选任何初始化选项
   - 点击 "Create repository"

2. **添加远程仓库**（替换YOUR_USERNAME）
   ```bash
   git remote add origin https://github.com/YOUR_USERNAME/step-counter.git
   ```

3. **推送代码**
   ```bash
   git push -u origin main
   ```

## 🔐 认证问题

如果推送时提示认证失败，需要使用Personal Access Token：

1. **创建Token**
   - 访问 https://github.com/settings/tokens
   - 点击 "Generate new token (classic)"
   - 勾选 `repo` 权限
   - 生成并复制token

2. **使用Token推送**
   ```bash
   git remote set-url origin https://YOUR_TOKEN@github.com/YOUR_USERNAME/step-counter.git
   git push -u origin main
   ```

## 📖 详细指南

完整的上传指南请查看：[docs/github_upload_guide.md](./docs/github_upload_guide.md)

## ✅ 验证成功

推送成功后，访问你的GitHub仓库应该能看到：
- README.md 显示在首页
- 完整的项目代码
- docs目录下的文档
- LICENSE文件

## 🎯 推送后的操作

1. **设置仓库描述**
   - 在仓库页面点击 ⚙️ Settings
   - 添加描述和标签（topics）

2. **创建Release**
   - 点击 "Releases" > "Create a new release"
   - 标签：v1.0
   - 上传APK文件

3. **更新README**
   - 将README中的 `YOUR_USERNAME` 替换为实际用户名

## 💡 提示

- 首次推送可能需要输入GitHub用户名和密码（或Token）
- 推荐配置SSH密钥以避免每次输入密码
- 详细的SSH配置方法见 [github_upload_guide.md](./docs/github_upload_guide.md)

---

**需要帮助？** 查看 [GitHub上传指南](./docs/github_upload_guide.md) 获取详细说明
