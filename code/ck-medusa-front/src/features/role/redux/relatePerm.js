import React, { PropTypes } from 'react';
import { Tree, Tag, } from 'antd';
const TreeNode = Tree.TreeNode;

export const toNodeData = data => data.map(item => {
  const result = { key: `o:${item.moduleId}`, title: `${item.name}` };
  const children = [];
  if (item.permDTOs) {
    item.permDTOs.forEach(perm => (children.push({ key: `p:${perm.permissionId}`, title: `${perm.name}` })));
  }
  if (item.childrenFrontModuleDTOs) {
    children.push(...toNodeData(item.childrenFrontModuleDTOs));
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
      if (k[0] === 'p') {
        return item;
      }
    }
    return null;
  });
}
const tagTitle = (node, keys) => {
  const text = node.key.startsWith('p:') ? `${node.title}[${node.key.split(':')[1]}]` :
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
