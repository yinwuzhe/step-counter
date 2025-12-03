#!/bin/bash

# 步数监测器 - GitHub推送脚本
# 使用方法: ./push_to_github.sh YOUR_GITHUB_USERNAME

echo "🚀 步数监测器 - GitHub推送脚本"
echo "================================"
echo ""

# 检查参数
if [ -z "$1" ]; then
    echo "❌ 错误: 请提供GitHub用户名"
    echo "使用方法: ./push_to_github.sh YOUR_GITHUB_USERNAME"
    echo ""
    echo "示例: ./push_to_github.sh willieyin"
    exit 1
fi

GITHUB_USERNAME=$1
REPO_NAME="step-counter"

echo "📝 配置信息:"
echo "   GitHub用户名: $GITHUB_USERNAME"
echo "   仓库名称: $REPO_NAME"
echo ""

# 检查是否已有远程仓库
if git remote | grep -q "origin"; then
    echo "⚠️  检测到已存在的远程仓库"
    git remote -v
    echo ""
    read -p "是否要删除现有远程仓库并重新配置? (y/n) " -n 1 -r
    echo ""
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        git remote remove origin
        echo "✅ 已删除现有远程仓库"
    else
        echo "❌ 取消操作"
        exit 1
    fi
fi

# 添加远程仓库
echo "🔗 添加远程仓库..."
git remote add origin git@github.com:$GITHUB_USERNAME/$REPO_NAME.git

# 显示远程仓库信息
echo "✅ 远程仓库已配置:"
git remote -v
echo ""

# 提示用户创建GitHub仓库
echo "📋 下一步操作:"
echo ""
echo "1. 访问 https://github.com/new"
echo "2. 填写仓库信息:"
echo "   - Repository name: $REPO_NAME"
echo "   - Description: 一款基于Android原生传感器的步数监测应用"
echo "   - 选择 Public 或 Private"
echo "   - ⚠️  不要勾选 'Initialize this repository with a README'"
echo "3. 点击 'Create repository'"
echo ""
read -p "完成GitHub仓库创建后，按回车键继续推送代码..." 

# 推送代码
echo ""
echo "📤 推送代码到GitHub..."
git push -u origin main

if [ $? -eq 0 ]; then
    echo ""
    echo "🎉 成功! 代码已推送到GitHub"
    echo ""
    echo "📍 仓库地址: https://github.com/$GITHUB_USERNAME/$REPO_NAME"
    echo ""
    echo "🔍 下一步建议:"
    echo "   1. 访问仓库页面验证代码"
    echo "   2. 在 Settings > About 中添加描述和标签"
    echo "   3. 创建第一个Release版本"
    echo "   4. 上传APK文件到Release"
    echo ""
else
    echo ""
    echo "❌ 推送失败"
    echo ""
    echo "可能的原因:"
    echo "   1. GitHub仓库尚未创建"
    echo "   2. 认证失败（需要Personal Access Token）"
    echo "   3. 网络连接问题"
    echo ""
    echo "💡 解决方案:"
    echo "   1. 确保已在GitHub创建仓库"
    echo "   2. 确保已配置SSH密钥:"
    echo "      ssh-keygen -t ed25519 -C \"your_email@example.com\""
    echo "      cat ~/.ssh/id_ed25519.pub  # 复制公钥到GitHub"
    echo "   3. 测试SSH连接:"
    echo "      ssh -T git@github.com"
    echo "   4. 如需使用HTTPS，修改远程URL:"
    echo "      git remote set-url origin https://github.com/$GITHUB_USERNAME/$REPO_NAME.git"
    echo ""
    echo "📖 详细指南请查看: docs/github_upload_guide.md"
fi
