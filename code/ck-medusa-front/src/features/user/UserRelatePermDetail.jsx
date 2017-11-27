import React from "react";
import {Tag, Row, Col, Tree} from "antd";
import {getPermTree} from "../../api/user";

const TreeNode = Tree.TreeNode;

export default class UserRelatePermDetail extends React.Component {

  state = {
    expandedKeys: [],
    autoExpandParent: true,
    perms: []
  };

  componentWillMount() {
    const {record} = this.props;
    this.querySelectedPermTree(record.userId, (err) => {
      if (err) {
        console.log(err);
      }
    });
  }

  querySelectedPermTree = (userId, callback) => {

    const promise = new Promise((resolve, reject) => {
      if (!userId) {
        reject(new Error('userId不能为空。'));
      }
      getPermTree({data: {userId}},
        (ret) => {
          console.log('querySelectedPermTree', ret);
          this.setState({perms: ret});
          if (ret.totalCount > 0) {
            reject(new Error(`${value}已被占用`))
          } else {
            resolve()
          }
        }
      );
    });
    promise.then(
      suc => callback(),
      err => callback(err),
    );
  };

  onExpand = (expandedKeys) => {
    this.setState({
      expandedKeys,
      autoExpandParent: false,
    });
  };

  render() {
    const loop = (data) => {
      if (data) {
        data.map((item) => {
          if (item.permDTOs) {
            return (
              <TreeNode key={`m-${item.moduleId}`} title={`${item.name} [moduleId: ${item.moduleId}]`}>
                {loop(item.permDTOs)}
              </TreeNode>
            );
          }
          return <TreeNode key={`p-${item.permissionId}`} title={`${item.name} [permissionId: ${item.permissionId}]`} isLeaf/>;
        });
      } else {
        return null;
      }
    };

    return (
      <div>
        <Tree
          showLine
          expandedKeys={this.state.expandedKeys}
          autoExpandParent={this.state.autoExpandParent}
          onExpand={this.onExpand}
        >
          {loop(this.state.perms)}
        </Tree>
      </div>
    );
  }
}
