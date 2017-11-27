import React, { PropTypes } from 'react';
import { Row, Col, Tree, Input, Tag } from 'antd';
import _ from 'lodash';
import moment from 'moment';
const TreeNode = Tree.TreeNode;
const Search = Input.Search;

const dataNode = data => data.map(item => {
  if (_.isNil(item.permissionId)) {
    let subnodes = item.childrenFrontModuleDTOs || item.permDTOs;
    return {
      key: `m-${item.moduleId}`,
      title: `${item.name}`,
      children: _.isNil(subnodes) ? undefined : dataNode(subnodes)
    }
  } else {
    return { key: `p-${item.permissionId}`, title: `${item.name}`, isLeaf: true }
  }

});

const getParentKey = (key, tree) => {
  let parentKey;
  for (let i = 0; i < tree.length; i++) {
    const node = tree[i];
    if (node.children) {
      if (node.children.some(item => item.key === key)) {
        parentKey = node.key;
      } else if (getParentKey(key, node.children)) {
        parentKey = getParentKey(key, node.children);
      }
    }
  }
  return parentKey;
};

export default class PermList extends React.Component {
  static propTypes = {};

  state = {
    expandedKeys: [],
    autoExpandParent: true,
    selectedKeys: [],
    permDetail: {},
    roles: [],
    allData: [],
  };

  onExpand = (expandedKeys) => {
    this.setState({
      expandedKeys,
      autoExpandParent: false,
    });
  };

  /**
   * 根据搜索框输入对权限记录集进行过滤
   */
  onChange = (e) => {
    const value = e.target.value;
    const expandedKeys = [];
    const searchKeys = data => data.map(item=> {
      if (item.key.indexOf(value) > -1 || item.title.indexOf(value) > -1) {
        expandedKeys.push(item.key);
      }
      if (item.children) {
        searchKeys(item.children);
      }
    });
    searchKeys(this.state.allData);

    this.setState({
      expandedKeys,
      searchValue: value,
      autoExpandParent: true,
    });
  };

  onSelect = (selectedKeys, info) => {
    if (_.isArray(selectedKeys) && !_.isEmpty(selectedKeys)) {
      let key = _.toString(selectedKeys[0]);
      if (_.startsWith(key, 'p-')) {
        let permId = _.trim(key, 'p-');

        const searchModules = data => {
          for (let module of data) {
            if (module.childrenFrontModuleDTOs) {
              searchModules(module.childrenFrontModuleDTOs);
            } else {
              if (module.permDTOs) {
                searchPerms(module.permDTOs);
              }
            }
          }
        };
        const searchPerms = data => {
          for (let perm of data) {
            if (perm.permDTOs) {
              return searchPerms(module.permDTOs);
            } else {
              if (_.toString(perm.permissionId) === _.toString(permId)) {
                this.setState({
                  permDetail: perm
                });
                break;
              }
            }
          }
        };

        searchModules(this.props.perm.list.result.dataList);

        this.props.onPermDetailKeyChange({ visible: true, permId: permId });
        this.props.onPermRolesSearch({ permId: permId });
      }
    }

    this.setState({ selectedKeys });
  };

  componentWillReceiveProps(nextProps) {
    if (this.props.perm.list.result !== nextProps.perm.list.result) {
      this.setState({
        allData: dataNode(nextProps.perm.list.result.dataList),
      });
    }

    if (this.props.perm.detail.roles !== nextProps.perm.detail.roles) {
      this.setState({
        roles: nextProps.perm.detail.roles
      });
    }
  }

  componentWillMount() {
    this.props.onPermDetailKeyChange({ visible: false });
    this.props.onPermListSearch();
  }

  render() {
    const loop = data => data.map((item) => {
      let title = item.title;
      if (item.title.indexOf(this.state.searchValue) > -1 || item.key.indexOf(this.state.searchValue) > -1) {
        if (item.key.indexOf('p-') > -1) {
          title = (
            <span style={{ color: '#CC3300' }}>{item.title}</span>
          );
        }
      }

      if (item.children) {
        return (
          <TreeNode key={item.key} title={title}>
            {loop(item.children)}
          </TreeNode>
        );
      }
      return <TreeNode key={item.key} title={title} />;
    });

    const rolesTags = data => data.map((item) => {
      return <Tag key={item.roleId}>{item.name}</Tag>;
    });

    let createTime = null;
    let modifyTime = null;
    if (!_.isNil(this.state.permDetail)) {
      createTime = moment(this.state.permDetail.createTime);
      modifyTime = moment(this.state.permDetail.modifyTime);
    }

    return (
      <Row>
        <Col span={12}>
          <h1>权限列表</h1>
          <br />
          <div>
            <Search style={{ width: '60%' }} placeholder="请输入权限名称或ID" onChange={this.onChange} />
          </div>
          <br />
          <Tree
            showLine
            expandedKeys={this.state.expandedKeys}
            autoExpandParent={this.state.autoExpandParent}
            selectedKeys={this.state.selectedKeys}
            onExpand={this.onExpand}
            onSelect={this.onSelect}
          >
            {loop(this.state.allData)}
          </Tree>
        </Col>

        <Col span={12}>
          <div hidden={!this.props.perm.detail.key.visible}>
            <div>
              <h1>权限详情</h1>
            </div>
            <br />
            <Row>
              <Col span={8}>
                id: {_.isNil(this.state.permDetail) ? '' : this.state.permDetail.permissionId}
              </Col>
              <Col span={8}>
                名称: {_.isNil(this.state.permDetail) ? '' : this.state.permDetail.name}
              </Col>
              <Col span={8} />
            </Row>
            <br />
            <Row>
              <Col span={8}>
                描述: {_.isNil(this.state.permDetail) ? '' : this.state.permDetail.description}
              </Col>
              <Col span={8}>
                表达式: {_.isNil(this.state.permDetail) ? '' : this.state.permDetail.expression}
              </Col>
              <Col span={8} />
            </Row>
            <br />
            <Row>
              <Col span={8}>
                创建时间: {_.isNull(createTime) ? '' : _.toString(createTime.format('YYYY/MM/DD HH:mm:ss'))}
              </Col>
              <Col span={8}>
                修改时间: {_.isNull(modifyTime) ? '' : _.toString(modifyTime.format('YYYY/MM/DD HH:mm:ss'))}
              </Col>
              <Col span={8} />
            </Row>
            <br />

            <div>
              <h2>权限关联的角色</h2>
              <br />
              <div>
                {rolesTags(this.state.roles)}
              </div>
            </div>
          </div>
        </Col>
      </Row>
    );
  }
}
