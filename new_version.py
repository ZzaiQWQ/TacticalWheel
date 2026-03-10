"""
一键创建新 MC 版本的模组项目
用法: python new_version.py <新版本名>
示例: python new_version.py fabric-1.21.12
"""
import sys, os, shutil

if len(sys.argv) < 2:
    print("用法: python new_version.py <新版本名>")
    print("示例: python new_version.py fabric-1.21.12")
    sys.exit(1)

new_version = sys.argv[1]
base = os.path.dirname(os.path.abspath(__file__))
versions_dir = os.path.join(base, 'versions')

# Find the latest existing version to copy from
existing = sorted([d for d in os.listdir(versions_dir)
                   if os.path.isdir(os.path.join(versions_dir, d))
                   and d.startswith('fabric-')])

if not existing:
    print("Error: No existing version found in versions/")
    sys.exit(1)

latest = existing[-1]
src = os.path.join(versions_dir, latest)
dst = os.path.join(versions_dir, new_version)

if os.path.exists(dst):
    print(f"Error: {new_version} already exists!")
    sys.exit(1)

print(f"Copying {latest} -> {new_version} ...")

# Copy all files from source version
for root, dirs, files in os.walk(src):
    for f in files:
        src_file = os.path.join(root, f)
        rel = os.path.relpath(src_file, src)
        dst_file = os.path.join(dst, rel)
        os.makedirs(os.path.dirname(dst_file), exist_ok=True)
        shutil.copy2(src_file, dst_file)

print(f"\nDone! New version created at: versions/{new_version}/")
print(f"\nNext steps:")
print(f"  1. Edit versions/{new_version}/gradle.properties")
print(f"     - Update minecraft_version, yarn_mappings, fabric_version")
print(f"  2. cd versions/{new_version}")
print(f"  3. gradlew.bat clean build")
print(f"  4. Fix any compilation errors from MC API changes")
