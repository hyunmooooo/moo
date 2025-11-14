package stu.board.notice;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

@Service("noticeService")
public class NoticeServiceImpl implements NoticeService{
	Logger log = Logger.getLogger(this.getClass());
	private static final String FILE_TOKEN = "/file/";
	
	@Resource(name="noticeDAO")
	private NoticeDAO noticeDAO;
	
	@Override
	public List<Map<String, Object>> selectNoticeList(Map<String, Object> map) throws Exception {
		return noticeDAO.selectNoticeList(map);
	}

	@Override
	public void insertNotice(Map<String, Object> map, HttpServletRequest request) throws Exception {
		noticeDAO.insertNotice(map);
	}

	@Override
	public Map<String, Object> selectNoticeDetail(Map<String, Object> map) throws Exception {
		Map<String, Object> resultMap = new HashMap<String,Object>();
		Map<String, Object> tempMap = noticeDAO.selectNoticeDetail(map);
		resultMap.put("map", tempMap);
		String content = tempMap != null ? (String) tempMap.get("NOTICE_CONTENT") : null;
		resultMap.put("list", extractEditorFiles(content));
		return resultMap;
	}

	@Override
	public void updateNotice(Map<String, Object> map, HttpServletRequest request) throws Exception{
		noticeDAO.updateNotice(map);
	}

	@Override
	public void deleteNotice(Map<String, Object> map) throws Exception {
		noticeDAO.deleteNotice(map);
	}
	
	private List<String> extractEditorFiles(String content) {
		List<String> files = new ArrayList<String>();
		if(content == null || content.length() == 0) {
			return files;
		}
		
		int searchIndex = 0;
		while(true) {
			int tokenIndex = content.indexOf(FILE_TOKEN, searchIndex);
			if(tokenIndex == -1) {
				break;
			}
			
			int pathStart = tokenIndex + FILE_TOKEN.length();
			int endDoubleQuote = content.indexOf("\"", pathStart);
			int endSingleQuote = content.indexOf("'", pathStart);
			int pathEnd = -1;
			
			if(endDoubleQuote == -1) {
				pathEnd = endSingleQuote;
			} else if(endSingleQuote == -1) {
				pathEnd = endDoubleQuote;
			} else {
				pathEnd = Math.min(endDoubleQuote, endSingleQuote);
			}
			
			if(pathEnd == -1) {
				break;
			}
			
			String fileName = content.substring(pathStart, pathEnd);
			if(fileName != null && fileName.trim().length() > 0) {
				files.add(fileName.trim());
			}
			
			searchIndex = pathEnd;
		}
		
		return files;
	}

}
