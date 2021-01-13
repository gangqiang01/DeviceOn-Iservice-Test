package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.EventMsg;

import java.util.List;


/**
 * @date ：Created in 1/15/20 5:08 PM
 * @description：realize api for handle EventMsg db
 */
public interface IEventMsgBean {
    public  boolean insertEvent(EventMsg eventMsg);
    public  boolean deleteEventByEid(long eid);
    public  boolean deleteEventAll();
    public  boolean deleteEventByType(int type);
    public boolean deleteEventByTypeList(List<Integer> typeList);
    public  boolean deleteEventAllInGroup(String groupname);
    public  boolean deleteEventAllInGroupAndType(String groupname, int type);
    public  boolean deleteEventAllInGroupAndTypeList(String groupname, List<Integer> typeList);
    public  List<EventMsg> getEvent();
    public  List<EventMsg> getEventByType(int type);
    public  List<EventMsg> getEventByPage(int currentPage, int limit);
    public  long getEventCount();

    public  List<EventMsg> getEventByPageFromDate(long beginTime, long endTime ,int currentPage, int limit);
    public  long getEventCountFromDate(long beginTime, long endTime);

    public  List<EventMsg> getEventByTypeAndPage(int type, int currentPage, int limit);
    public  List<EventMsg> getEventByTypeListAndPage(List<Integer> typeList, int currentPage, int limit);
    public  long getEventCountByType(int type);
    public  long getEventCountByTypeList(List<Integer> typeList);


    public  List<EventMsg> getEventByTypeListAndPageFromDate(long beginTime, long endTime ,List<Integer> typeList, int currentPage, int limit);
    public  long getEventCountByTypeListFromDate(long beginTime, long endTime ,List<Integer> typeList);

    public  List<EventMsg> getEventInGroupByAllAndPage(String groupname,  int type, int currentPage, int limit);
    public  long getEventCountInGroupByAll(String groupname,  int type);

    public  List<EventMsg> getEventInGroupByTypeAndPage(String groupname, int type, int currentPage, int limit);
    public  List<EventMsg> getEventInGroupByTypeListAndPage(String groupname, List<Integer> typeList, int currentPage, int limit);
    public  long getEventCountInGroupByType(String groupname, int type);
    public  long getEventCountInGroupByTypeList(String groupname, List<Integer> typeList);

    public  List<EventMsg> getEventInGroupByTypeListAndPageFromDate(long beginTime, long endTime , String groupname, List<Integer> typeList, int currentPage, int limit);
    public  long getEventCountInGroupByTypeListFromDate(long beginTime, long endTime ,String groupname, List<Integer> typeList);

    public  List<EventMsg> getEventInGroupByPage(String groupname, int currentPage, int limit);
    public  long getEventCountInGroup(String groupname);

    public  List<EventMsg> getEventInGroupByPageFromDate(long beginTime, long endTime ,String groupname, int currentPage, int limit);
    public  long getEventCountInGroupFromDate(long beginTime, long endTime, String groupname);

    public  List<EventMsg> getEventByPageAndKeywords(List<Integer> typeList, String keywords, int currentPage, int limit);
    public  long getEventCountByKeywords(List<Integer> typeList, String keywords);

    public  List<EventMsg> getEventByPageAndKeywordsInGroup(String groupname, List<Integer> typeList, String keywords, int currentPage, int limit);
    public  long getEventCountByKeywordsInGroup(String groupname, List<Integer> typeList, String keywords);

    // solution app get event msg
    public List<EventMsg> getEventByPageAndTypeAndPkgname(int type, String pkgname, int currentPage, int limit);
    public List<EventMsg> getEventTypeAndPkgname(int type, String pkgname);
    public long getEventCountByTypeAndPkgname(int type, String pkgname);
    public  List<EventMsg> getEventByPageAndTypeAndPkgnameAndKeywords(int type,String pkgname, String keywords, int currentPage, int limit);
    public  List<EventMsg> getEventByTypeAndPkgnameAndKeywords(int type,String pkgname, String keywords);
    public  long getEventCountByTypeAndAndPkgnameAndKeywords(int type, String pkgname, String keywords);
    public boolean deleteEventAllByPkgnameAndType(int type, String pkgname);

    //device monitor
    public  List<EventMsg> getEventByTypeListAndPageAndPkgname(String pkgname, List<Integer> typeList, int currentPage, int limit);
    public long getEventCountByTypeListAndPageAndPkgname(String pkgname, List<Integer> typeList);

    public  List<EventMsg> getEventByTypeListAndPageAndPkgnameFromDate(String pkgname, long beginTime, long endTime, List<Integer> typeList, int currentPage, int limit);
    public long getEventCountByTypeListAndPageAndPkgnameFromDate(String pkgname, long beginTime, long endTime, List<Integer> typeList);

    public  List<EventMsg> getEventByTypeListAndPageAndPkgnameInGroupFromDate(String groupname, String pkgname, long beginTime, long endTime, List<Integer> typeList, int currentPage, int limit);
    public long getEventCountByTypeListAndPageAndPkgnameInGroupFromDate(String groupname, String pkgname, long beginTime, long endTime, List<Integer> typeList);

    public  List<EventMsg> getEventByTypeListAndPageAndPkgnameInGroup(String groupname, String pkgname, List<Integer> typeList, int currentPage, int limit);
    public long getEventCountByTypeListAndPageAndPkgnameInGroup(String groupname, String pkgname, List<Integer> typeList);
}
