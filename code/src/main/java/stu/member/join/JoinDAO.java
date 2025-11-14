package stu.member.join;

import java.util.List; // ★ List import 추가 필요
import java.util.Map;

import org.springframework.stereotype.Repository;

import stu.common.dao.AbstractDao;

@Repository("joinDAO")
public class JoinDAO extends AbstractDao {

    //
    public void insertMember(Map<String, Object> map) throws Exception {
        insert("join.insertMember", map);
        insert("join.insertDefaultPoint", map);
    }

    public int selectIdCheck(String MEMBER_ID) throws Exception{
        return (int)selectOne("join.selectIdCheck", MEMBER_ID);
    }

    public int selectEmailCheck(String MEMBER_EMAIL) throws Exception{
        return (int)selectOne("join.selectEmailCheck", MEMBER_EMAIL);
    }

    // ★ 주소 검색 리스트 조회 메서드 추가
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> selectZipcodeList(Map<String, Object> map) throws Exception {
        // SQL ID: join.selectZipcodeList를 호출
        return (List<Map<String, Object>>)selectList("join.selectZipcodeList", map);
    }
}