import os
import shutil
import sys


def get_available_versions():
    """获取所有可用的版本号（x值）"""
    versions = []

    if not os.path.exists("versions"):
        print("错误：versions 文件夹不存在！")
        return versions

    # 遍历 versions 文件夹
    for item in os.listdir("versions"):
        item_path = os.path.join("versions", item)

        # 检查是否是文件夹且符合 1.21.x 格式
        if os.path.isdir(item_path):
            try:
                # 提取 x 值
                # 检查是否有 build/libs 子目录
                build_path = os.path.join(item_path, "build", "libs")
                if os.path.exists(build_path) and os.listdir(build_path):
                    versions.append(item)
            except (IndexError, ValueError):
                continue

    return sorted(versions, key=lambda x: int(x) if x.isdigit() else x)


def copy_new_files(x_value):
    """复制指定版本的文件"""
    # 构建源目录路径
    source_dir = f"versions\\{x_value}\\build\\libs"

    # 目标目录
    target_dir = "allBuild"

    # 检查源目录是否存在
    if not os.path.exists(source_dir):
        print(f"错误：源目录 '{source_dir}' 不存在！")
        return False

    # 确保目标目录存在，如果不存在则创建
    if not os.path.exists(target_dir):
        os.makedirs(target_dir)
        print(f"已创建目标目录: {target_dir}")

    # 获取源目录中的所有文件
    source_files = []
    for file in os.listdir(source_dir):
        file_path = os.path.join(source_dir, file)
        if os.path.isfile(file_path):
            source_files.append(file)

    if not source_files:
        print(f"源目录 '{source_dir}' 中没有文件可复制。")
        return True

    copied_count = 0
    skipped_count = 0

    print(f"从 '{source_dir}' 复制文件到 '{target_dir}'...")
    print("-" * 50)

    # 遍历源目录中的文件
    for file_name in source_files:
        source_file = os.path.join(source_dir, file_name)
        target_file = os.path.join(target_dir, file_name)

        # 检查目标文件是否已存在
        if os.path.exists(target_file):
            print(f"跳过 '{file_name}' (已存在)")
            skipped_count += 1
        else:
            try:
                shutil.copy2(source_file, target_file)
                print(f"复制 '{file_name}'")
                copied_count += 1
            except Exception as e:
                print(f"复制 '{file_name}' 时出错: {e}")

    print("-" * 50)
    print(f"复制完成: {copied_count} 个文件已复制, {skipped_count} 个文件已跳过")
    return True


def main():
    # 获取可用的版本
    available_versions = get_available_versions()

    if not available_versions:
        print("未找到任何可用的版本！")
        print("请确保 versions 文件夹存在，并且包含格式为 1.21.x 的子文件夹")
        return

    # 显示可用版本
    for version in available_versions:
        copy_new_files(version)


if __name__ == "__main__":
    main()