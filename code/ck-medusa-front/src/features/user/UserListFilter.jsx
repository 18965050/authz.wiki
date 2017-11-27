import React from 'react';
import _ from 'lodash';
import moment from 'moment';
import { Form, Row, Col, Input, Button, Icon, DatePicker, Select, TreeSelect } from 'antd';
import './UserListFilter.less';
const RangePicker = DatePicker.RangePicker;
const FormItem = Form.Item;
const Option = Select.Option;

const formItemLayout = {
  labelCol: { span: 5 },
  wrapperCol: { span: 7 },
};

const getTreeData = (data) => {
  let treeData = [];
  treeData.push({
    key: 'o-all',
    value: '',
    title: '全部',
    children: []
  });
  if (_.isArray(data)) {
    data.map((item) => {
      let node;
      if (item.children) {
        node = {
          key: `o-${item.organizeId}`,
          value: `${item.organizeId}`,
          title: `${item.name}`,
          children: getTreeData(item.children)
        };
      } else {
        node = { key: `o-${item.organizeId}`, value: `${item.organizeId}`, title: `${item.name}` };
      }
      treeData.push(node);
    });
  }
  return treeData;
};

class UserListFilter extends React.Component {
  state = {
    expand: false,
  };

  componentWillMount() {
    this.onSearchUserList();
    this.onSearchOrgList();
  }

  /**
   * 响应查询过滤条件框中的回车事件
   * @param e
   */
  onKeyDown = (e) => {
    if (e.key === 'Enter') {
      this.onSearchUserList();
    }
  };

  onChange = (k, v) => {
    this.props.onUserListFilterChange({ [k]: v });
  };

  onChangeStatus = (value) => {
    if (_.isNil(value) || _.isEqual(value, '')) {
      this.onChange('statusEq', undefined)
    } else {
      this.onChange('statusEq', _.toNumber(value))
    }
  };

  onReset = () => {
    this.props.onUserListFilterChange({
      userIdEq: undefined,
      wnoLike: undefined,
      nameLike: undefined,
      statusEq: undefined,
      modifyNameLike: undefined,
      modifyTimeGt: undefined,
      modifyTimeLt: undefined,
      organizeIdEq: undefined,
      pageIndex: 1,
      limit: 10
    });
  };

  onToggle = () => {
    const { expand } = this.state;
    this.setState({ expand: !expand });
  };

  onSearchUserList = () => {
    const filter = this.props.user.list.filter;
    filter.pageIndex = 1;
    filter.limit = 10;
    console.log('onSearchUserList', filter);
    this.props.onUserListFilterChange(filter);
    this.props.onUserListSearch(filter);
  };

  onSearchOrgList = () => {
    this.props.onOrgListSearch();
  };

  onChangeOrg = (value) => {
    this.setState({ organizeId: value });
  };

  render() {
    const { user, form } = this.props;

    return (
      <div className="user-search-filter" onKeyDown={this.onKeyDown}>
        <Row gutter={40}>
          <Col span={8} key='userId'>
            <FormItem {...formItemLayout} label="ID">
              <Input placeholder="请输入" style={{ width: 250 }} value={user.list.filter.userIdEq}
                     onChange={ e => this.onChange('userIdEq', e.target.value)} />
            </FormItem>
          </Col>
          <Col span={8} key='wno'>
            <FormItem {...formItemLayout} label="工号">
              <Input placeholder="请输入" style={{ width: 250 }} value={user.list.filter.wnoLike}
                     onChange={ e => this.onChange('wnoLike', e.target.value)} />
            </FormItem>
          </Col>
          <Col span={8} key='name'>
            <FormItem {...formItemLayout} label="姓名">
              <Input placeholder="请输入" style={{ width: 250 }} value={user.list.filter.nameLike}
                     onChange={ e => this.onChange('nameLike', e.target.value)} />
            </FormItem>
          </Col>
        </Row>
        <Row gutter={40} style={{ display: this.state.expand ? 'none' : '' }}>
          <Col span={8} key='status'>
            <FormItem {...formItemLayout} label="状态">
              <Select style={{ width: 250 }} value={_.toString(user.list.filter.statusEq) || ''}
                      onChange={this.onChangeStatus}>
                <Option value="">全部</Option>
                <Option value="0">启用</Option>
                <Option value="-2">停用</Option>
              </Select>
            </FormItem>
          </Col>
          <Col span={8} key='modifyName'>
            <FormItem {...formItemLayout} label="修改人">
              <Input placeholder="请输入" style={{ width: 250 }} value={user.list.filter.modifyNameLike}
                     onChange={ e => this.onChange('modifyNameLike', e.target.value)} />
            </FormItem>
          </Col>
          <Col span={8} key='modifyTime'>
            <FormItem {...formItemLayout} label="修改时间">
              <RangePicker
                format="YYYY-MM-DD HH:mm"
                placeholder={['起始时间', '结束时间']}
                style={{ width: 250 }}
                value={user.list.filter.modifyTimeGt && user.list.filter.modifyTimeLt ? [
                  moment(user.list.filter.modifyTimeGt, 'YYYY-MM-DD HH:mm'),
                  moment(user.list.filter.modifyTimeLt, 'YYYY-MM-DD HH:mm'),
                ] : []}
                onChange={ (dates, dateStrings) => {
                  if (_.isEqual(dateStrings[0], '')) {
                    this.onChange('modifyTimeGt', undefined);
                  } else {
                    this.onChange('modifyTimeGt', `${dateStrings[0]}:00`);
                  }

                  if (_.isEqual(dateStrings[1], '')) {
                    this.onChange('modifyTimeLt', undefined);
                  } else {
                    this.onChange('modifyTimeLt', `${dateStrings[1]}:00`);
                  }
                }}
              />
            </FormItem>
          </Col>
        </Row>
        <Row gutter={40} style={{ display: this.state.expand ? 'none' : '' }}>
          <Col span={8} key='organizeId'>
            <FormItem {...formItemLayout} label={`部门`}>
              <TreeSelect
                style={{ width: 250 }}
                value={user.list.filter.organizeIdEq || ''}
                dropdownStyle={{ maxHeight: 400, overflow: 'auto' }}
                placeholder="Please select"
                treeData={getTreeData(user.org.list)}
                treeDefaultExpandAll
                onChange={ value => this.onChange('organizeIdEq', value)}
              />
            </FormItem>
          </Col>
        </Row>
        <Row type="flex" justify="end">
          <Col span={6} offset={16}>
            <Button type="primary" htmlType="submit" onClick={this.onSearchUserList}>搜索</Button>
            <Button style={{ marginLeft: 8 }} onClick={this.onReset}>重置</Button>
            <a style={{ marginLeft: 8, fontSize: 12 }} onClick={this.onToggle}>
              {this.state.expand ? '展开' : '收起'} <Icon type={this.state.expand ? 'down' : 'up'} />
            </a>
          </Col>
        </Row>
      </div>
    );
  }
}
const WrappedUserListFilter = Form.create()(UserListFilter);
export default WrappedUserListFilter;
