export const guid = () => {
  function s4() {
    return (((1 + Math.random()) * 0x10000) | 0).toString(16).substring(1);
  }
  return `${s4()}${s4()}-${s4()}-${s4()}-${s4()}-${s4()}${s4()}${s4()}`;
};


// https://zhuanlan.zhihu.com/p/28987677
export const rndstr = () => {
  return Math.random().toString(36).substring(2);
}
