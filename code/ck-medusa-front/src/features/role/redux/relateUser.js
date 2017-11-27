import React, { PropTypes } from 'react';
import { Tree, Tag } from 'antd';
const TreeNode = Tree.TreeNode;

export const toNodeData = data => data.map(item => {
  const result = (item.organizeId || item.organizeId === 0) ? { key: `o:${item.organizeId}`, title: `${item.name}` } :
    {
      key: `u:${item.userId}`,
      title: `${item.name || item.loginname}`
    };
  const children = [];
  if (item.userDTOs) {
    item.userDTOs.forEach(user => (children.push({
      key: `u:${user.userId}`,
      title: `${user.name || user.loginname}`
    })));
  }
  if (item.childrenFrontOrganDTOs) {
    const next = toNodeData(item.childrenFrontOrganDTOs);
    if (next && next.length) {
      // 组织下无用户时会导致界面无法选择全选，这里把组织下无用户的过滤掉
      const nextFilter = next.filter(n => n.key.startsWith('u') || (n.children && n.children.length));
      children.push(...nextFilter);
    }
  }
  if (children.length) {
    result.children = children;
  }
  return result;
});

export const filterNodeData = (data, keys, all = false) => {
  return data.filter(item => {
    const ok = keys.indexOf(item.key) !== -1 || all;
    if (item.children) {
      item.children = filterNodeData(item.children, keys, ok);
      return ok || (item.children && item.children.length);
    }
    return ok;
  });
}


// 只取叶子节点数据
export const leavesNodeData = (data) => {
  return data.map(item => {
    if (item.key) {
      const k = item.key.split(':');
      if (k[0] === 'o' && item.children)  {
        return leavesNodeData(item.children)
      }
      if (k[0] === 'u') {
        return item;
      }
    }
    return null;
  });
}

export const tagTitle = (node, keys) => {
  const text = node.key.startsWith('u:') ? `${node.title}[${node.key.split(':')[1]}]` :
    node.title;
  if (keys && keys.length && keys.includes(node.key)) {
    return <Tag color="red">{text}</Tag>
  }
  return text;
}

export const toTreeNode = (nodes, keys) => nodes.map((node) => {
  if (node.children) {
    return (
      <TreeNode key={node.key} title={tagTitle(node, keys)}>
        {toTreeNode(node.children, keys)}
      </TreeNode>
    );
  }
  return <TreeNode key={node.key} title={tagTitle(node, keys)} />;
});
